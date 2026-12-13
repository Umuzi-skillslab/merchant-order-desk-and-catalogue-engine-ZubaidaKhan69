package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;

/**
 * Fallback when no primary rule matches (Capstone 3 — students define when this applies).
 */
public class FallbackRule extends AbstractRoutingRule {

    public FallbackRule(int priority) {
        super(priority);
    }

    @Override
    public boolean matches(Transaction transaction) {
        return true;
    }

    @Override
    public String targetProvider() {
        return null; // This rule does not specify a target provider, it just serves as a fallback
    }

    @Override
    public String ruleId() {
        return "FALLBACK";
    }
}
