package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

import java.util.Objects;

/**
 * Routing rule for high-value transactions.
 *
 * Matches transactions with amounts greater than
 * or equal to the configured routing threshold.
 *
 * The target provider is defined in RoutingConfig.
 */
public class HighAmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public HighAmountRoutingRule(
            int priority,
            RoutingConfig config) {

        super(priority);

        this.config = Objects.requireNonNull(
                config,
                "Routing configuration cannot be null"
        );
    }

    @Override
    public boolean matches(Transaction transaction) {

        return transaction.getAmount()
                .compareTo(config.getLowAmountThreshold()) >= 0;
    }

    @Override
    public String targetProvider() {
        return config.getHighAmountProvider();
    }

    @Override
    public String ruleId() {
        return "HIGH_AMOUNT";
    }
}