package com.paynestsystem.routing;

import com.paynestsystem.domain.Transaction;
import com.paynestsystem.rules.AbstractRoutingRule;

public class TestRoutingRule extends AbstractRoutingRule {

    private final String targetProvider;
    private final String ruleId;

    public TestRoutingRule(int priority, String targetProvider, String ruleId) {

        super(priority);
        this.targetProvider = targetProvider;
        this.ruleId = ruleId;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return true;
    }

    @Override
    public String targetProvider() {
        return targetProvider;
    }

    @Override
    public String ruleId() {
        return ruleId;
    }
}
