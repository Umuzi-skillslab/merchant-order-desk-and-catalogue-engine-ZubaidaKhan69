package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;
import com.paynestsystem.config.RoutingConfig;

public class HighAmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public HighAmountRoutingRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return transaction.getAmount().compareTo(config.getLowAmountThreshold()) >= 0;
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
