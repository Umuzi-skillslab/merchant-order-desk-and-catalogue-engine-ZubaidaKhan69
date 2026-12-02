package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

/**
 * Example rule keyed on amount (Capstone 3 — students define thresholds and behavior).
 */
public class AmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public AmountRoutingRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return transaction.getAmount().compareTo(config.getLowAmountThreshold()) < 0;
    }
}
