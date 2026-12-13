package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

/**
 * Example rule keyed on amount (Capstone 3 — students define thresholds and behavior).
 */
public class LowAmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public LowAmountRoutingRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return transaction.getAmount().compareTo(config.getLowAmountThreshold()) < 0;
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
