package com.paynestsystem.rules;

/**
 * Base class for routing rules.
 *
 * Provides shared priority handling.
 * Lower priority numbers are evaluated first.
 *
 * Concrete subclasses implement:
 * - matches()
 * - targetProvider()
 * - ruleId()
 */
public abstract class AbstractRoutingRule implements RoutingRule {

    protected final int priority;

    protected AbstractRoutingRule(int priority) {
        this.priority = priority;
    }

    @Override
    public int priority() {
        return priority;
    }
}
