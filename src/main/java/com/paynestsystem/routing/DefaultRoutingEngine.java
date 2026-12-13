package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.RoutingRule;

import java.util.ArrayList;
import java.util.List;

public class DefaultRoutingEngine implements RoutingEngine {

    private final RoutingConfig config;
    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;

    public DefaultRoutingEngine(
            List<RoutingRule> rules,
            List<PaymentProvider> providers,
            RoutingConfig config) {

        this.rules = new ArrayList<>(rules);
        this.providers = new ArrayList<>(providers);
        this.config = config;
    }

    @Override
    public RouteDecision route(Transaction transaction) {

        List<String> appliedRules =
                new ArrayList<>();

        rules.sort(
                (r1, r2) ->
                        Integer.compare(
                                r1.priority(),
                                r2.priority()
                        )
        );

        boolean bankSupported = false;

        for (RoutingRule rule : rules) {

            if (rule.matches(transaction)) {

                if (!(rule instanceof FallbackRule)) {
                    appliedRules.add(
                            rule.ruleId()
                    );
                }

                if (rule instanceof BankSupportRule) {
                    bankSupported = true;
                }
            }
        }

        if (!bankSupported) {

            return new RouteDecision(
                    null,
                    "Unsupported bank: "
                            + transaction.getBank(),
                    appliedRules,
                    false
            );
        }

        for (RoutingRule rule : rules) {

            if (!rule.matches(transaction)) {
                continue;
            }

            if (rule.targetProvider() == null) {
                continue;
            }

            // PRIMARY ROUTING
            for (PaymentProvider provider : providers) {

                if (provider.getProviderName()
                        .equals(rule.targetProvider())
                        && providerSupportsBank(
                                provider,
                                transaction.getBank()
                        )
                        && provider.isAvailable()) {

                    return new RouteDecision(
                            provider,
                            "Rule "
                                    + rule.ruleId()
                                    + " routed transaction to "
                                    + provider.getProviderName(),
                            appliedRules,
                            false
                    );
                }
            }

            // FALLBACK ROUTING
            for (PaymentProvider provider : providers) {

                if (!provider.isAvailable()) {
                    continue;
                }

                if (provider.getProviderName()
                        .equals(rule.targetProvider())) {
                    continue;
                }

                if (!providerSupportsBank(
                        provider,
                        transaction.getBank())) {
                    continue;
                }

                appliedRules.add(
                        "FALLBACK"
                );

                return new RouteDecision(
                        provider,
                        "Primary provider unavailable. Routed to "
                                + provider.getProviderName()
                                + " as fallback.",
                        appliedRules,
                        true
                );
            }
        }

        return new RouteDecision(
                null,
                "No available providers for routing.",
                appliedRules,
                false
        );
    }

    private boolean providerSupportsBank(
            PaymentProvider provider,
            String bank) {

        return switch (provider.getProviderName()) {

            case "ProviderA" ->
                    config.providerASupportsBank(bank);

            case "ProviderB" ->
                    config.providerBSupportsBank(bank);

            default -> false;
        };
    }
}