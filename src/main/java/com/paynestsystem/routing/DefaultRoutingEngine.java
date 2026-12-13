package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.risk.BasicRiskEvaluator;
import com.paynestsystem.risk.RiskAssessment;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.RoutingRule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DefaultRoutingEngine implements RoutingEngine {

    private final RoutingConfig config;
    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;
    private final BasicRiskEvaluator riskEvaluator;

    public DefaultRoutingEngine(
            List<RoutingRule> rules,
            List<PaymentProvider> providers,
            RoutingConfig config) {

        this.config = Objects.requireNonNull(
                config,
                "Routing configuration cannot be null"
        );

        this.rules = new ArrayList<>(
                Objects.requireNonNull(rules)
        );

        this.rules.sort(
                Comparator.comparingInt(RoutingRule::priority)
        );

        this.providers = new ArrayList<>(
                Objects.requireNonNull(providers)
        );

        this.riskEvaluator = new BasicRiskEvaluator(config);
    }

    @Override
    public RouteDecision route(Transaction transaction) {

        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null"
        );

        // Evaluate transaction risk.
        RiskAssessment risk =
                riskEvaluator.assess(transaction);

        List<String> appliedRules = new ArrayList<>();
        List<RuleEvaluation> audit = new ArrayList<>();

        boolean bankSupported = false;

        String primaryProvider = null;
        PaymentProvider selectedProvider = null;

        String reason = null;
        boolean fallbackUsed = false;

        /*
         * STEP 1: Validate bank support.
         */
        for (RoutingRule rule : rules) {

            if (!(rule instanceof BankSupportRule)) {
                continue;
            }

            boolean matched = rule.matches(transaction);

            audit.add(
                    new RuleEvaluation(
                            rule.ruleId(),
                            matched,
                            false,
                            matched
                                    ? "Bank is supported"
                                    : "Bank is not supported"
                    )
            );

            if (matched) {
                bankSupported = true;
                appliedRules.add(rule.ruleId());
            }
        }

        /*
         * STEP 2: Reject unsupported banks.
         */
        if (!bankSupported) {

            for (RoutingRule rule : rules) {

                if (rule instanceof BankSupportRule) {
                    continue;
                }

                audit.add(
                        new RuleEvaluation(
                                rule.ruleId(),
                                false,
                                false,
                                "Skipped: unsupported bank"
                        )
                );
            }

            return createDecision(
                    null,
                    "Unsupported bank: " + transaction.getBank(),
                    appliedRules,
                    audit,
                    false,
                    risk
            );
        }

        /*
         * STEP 3: Evaluate primary routing rules.
         *
         * Lower priority numbers execute first.
         * The first eligible matching rule selects the provider.
         *
         * All primary rules are evaluated for audit purposes.
         */
        for (RoutingRule rule : rules) {

            if (rule instanceof BankSupportRule
                    || rule instanceof FallbackRule) {
                continue;
            }

            boolean matched = rule.matches(transaction);

            String targetProvider =
                    matched ? rule.targetProvider() : null;

            PaymentProvider candidate = null;

            if (matched && targetProvider != null) {

                candidate = findEligibleProvider(
                        targetProvider,
                        transaction.getBank()
                );
            }

            boolean selected =
                    candidate != null && selectedProvider == null;

            String evaluationReason;

            if (!matched) {

                evaluationReason = "Rule did not match";

            } else if (targetProvider == null) {

                evaluationReason =
                        "Rule matched but has no target provider";

            } else if (selected) {

                evaluationReason =
                        "Rule selected " + targetProvider;

            } else if (selectedProvider != null) {

                evaluationReason =
                        "Rule matched but a higher-priority rule "
                                + "already selected a provider";

            } else {

                evaluationReason =
                        "Target provider unavailable "
                                + "or does not support the bank";
            }

            audit.add(
                    new RuleEvaluation(
                            rule.ruleId(),
                            matched,
                            selected,
                            evaluationReason
                    )
            );

            /*
             * IMPORTANT FIX:
             *
             * Record matching rules even when their
             * preferred provider cannot process the transaction.
             */
            if (matched && targetProvider != null) {

                appliedRules.add(rule.ruleId());

                // Remember the first matching routing preference.
                if (primaryProvider == null) {
                    primaryProvider = targetProvider;
                }

                // The first eligible rule wins.
                if (selected) {

                    selectedProvider = candidate;

                    reason =
                            "Rule "
                                    + rule.ruleId()
                                    + " routed transaction to "
                                    + candidate.getProviderName();
                }
            }
        }

        /*
         * STEP 4: Evaluate fallback rules.
         *
         * FallbackRule determines whether an eligible
         * alternative provider exists.
         */
        for (RoutingRule rule : rules) {

            if (!(rule instanceof FallbackRule fallbackRule)) {
                continue;
            }

            if (selectedProvider != null) {

                audit.add(
                        new RuleEvaluation(
                                rule.ruleId(),
                                false,
                                false,
                                "Skipped: primary routing succeeded"
                        )
                );

                continue;
            }

            boolean matched = fallbackRule.matches(
                    transaction,
                    primaryProvider,
                    providers,
                    this::providerSupportsBank
            );

            PaymentProvider candidate = matched
                    ? fallbackRule.selectProvider(
                            transaction,
                            primaryProvider,
                            providers,
                            this::providerSupportsBank
                    )
                    : null;

            boolean selected =
                    candidate != null && selectedProvider == null;

            audit.add(
                    new RuleEvaluation(
                            rule.ruleId(),
                            matched,
                            selected,
                            selected
                                    ? "Fallback selected "
                                            + candidate.getProviderName()
                                    : matched
                                            ? "Fallback matched but "
                                                    + "another provider was selected"
                                            : "No eligible fallback provider"
                    )
            );

            if (selected) {

                selectedProvider = candidate;

                fallbackUsed = true;

                appliedRules.add(rule.ruleId());

                reason =
                        "Primary provider unavailable or unsupported. "
                                + "Routed to "
                                + candidate.getProviderName()
                                + " as fallback.";
            }
        }

        /*
         * STEP 5: Handle unsuccessful routing.
         */
        if (selectedProvider == null) {

            reason = "No available providers for routing.";
        }

        /*
         * STEP 6: Return the complete routing decision.
         */
        return createDecision(
                selectedProvider,
                reason,
                appliedRules,
                audit,
                fallbackUsed,
                risk
        );
    }

    /*
     * Finds an available provider that supports
     * the transaction's bank.
     */
    private PaymentProvider findEligibleProvider(
            String providerName,
            String bank) {

        for (PaymentProvider provider : providers) {

            if (provider.getProviderName().equals(providerName)
                    && provider.isAvailable()
                    && providerSupportsBank(providerName, bank)) {

                return provider;
            }
        }

        return null;
    }

    /*
     * Checks bank support using RoutingConfig.
     */
    private boolean providerSupportsBank(
            String providerName,
            String bank) {

        return config.providerSupportsBank(
                providerName,
                bank
        );
    }

    /*
     * Creates a routing decision containing
     * provider selection, audit information,
     * and risk assessment results.
     */
    private RouteDecision createDecision(
            PaymentProvider provider,
            String reason,
            List<String> appliedRules,
            List<RuleEvaluation> audit,
            boolean fallbackUsed,
            RiskAssessment risk) {

        return new RouteDecision(
                provider,
                reason,
                appliedRules,
                audit,
                fallbackUsed,
                risk.riskLevel(),
                risk.reasons()
        );
    }
}