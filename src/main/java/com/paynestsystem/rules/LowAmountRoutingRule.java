package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

import java.util.Objects;

/**
 * Routing rule for low-value transactions.
 *
 * Matches transactions with amounts below the
 * configured low-amount threshold.
 *
 * The target provider is defined in RoutingConfig.
 */
public class LowAmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public LowAmountRoutingRule(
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
                .compareTo(config.getLowAmountThreshold()) < 0;
    }

    @Override
    public String targetProvider() {
        return config.getLowAmountProvider();
    }

    @Override
    public String ruleId() {
        return "LOW_AMOUNT";
    }
}