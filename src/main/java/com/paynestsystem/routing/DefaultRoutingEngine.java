package com.paynestsystem.routing;

import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.rules.AmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.RoutingRule;

import java.util.ArrayList;
import java.util.List;

public class DefaultRoutingEngine implements RoutingEngine {

    private static final String PROVIDER_A = "ProviderA";
    private static final String PROVIDER_B = "ProviderB";

    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;

    public DefaultRoutingEngine(
            List<RoutingRule> rules,
            List<PaymentProvider> providers) {

        this.rules = new ArrayList<>(rules);
        this.providers = new ArrayList<>(providers);
    }

    @Override
    public RouteDecision route(Transaction transaction) {

        List<String> appliedRules =
                new ArrayList<>();

        /*
         * Lower priority number = higher priority.
         */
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

                appliedRules.add(
                        rule.getClass()
                                .getSimpleName()
                );

                if (rule instanceof BankSupportRule) {
                    bankSupported = true;
                }
            }
        }

        /*
         * Unsupported bank.
         */
        if (!bankSupported) {

            return new RouteDecision(
                    null,
                    "Unsupported bank: "
                            + transaction.getBank(),
                    appliedRules,
                    false
            );
        }

        boolean lowAmountMatch = false;

        for (RoutingRule rule : rules) {

            if (rule instanceof AmountRoutingRule
                    && rule.matches(transaction)) {

                lowAmountMatch = true;
                break;
            }
        }

        /*
         * Primary routing.
         */
        for (PaymentProvider provider : providers) {

            if (lowAmountMatch
                    && provider.getProviderName()
                               .equals(PROVIDER_A)
                    && provider.isAvailable()) {

                return new RouteDecision(
                        provider,
                        "Low amount transaction routed to ProviderA",
                        appliedRules,
                        false
                );
            }

            if (!lowAmountMatch
                    && provider.getProviderName()
                               .equals(PROVIDER_B)
                    && provider.isAvailable()) {

                return new RouteDecision(
                        provider,
                        "High amount transaction routed to ProviderB",
                        appliedRules,
                        false
                );
            }
        }

        /*
         * Fallback routing.
         */
        for (PaymentProvider provider : providers) {

            if (lowAmountMatch
                    && provider.getProviderName()
                               .equals(PROVIDER_B)
                    && provider.isAvailable()) {

                return new RouteDecision(
                        provider,
                        "ProviderA unavailable. Routed to ProviderB as fallback.",
                        appliedRules,
                        true
                );
            }

            if (!lowAmountMatch
                    && provider.getProviderName()
                               .equals(PROVIDER_A)
                    && provider.isAvailable()) {

                return new RouteDecision(
                        provider,
                        "ProviderB unavailable. Routed to ProviderA as fallback.",
                        appliedRules,
                        true
                );
            }
        }

        /*
         * No provider available.
         */
        return new RouteDecision(
                null,
                "No available providers for routing.",
                appliedRules,
                false
        );
    }
}