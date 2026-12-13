package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;

/**
 * Defines a rule used during payment routing.
 *
 * Rules are evaluated in priority order.
 * Lower priority numbers execute first.
 */
public interface RoutingRule {

    /**
     * Checks whether this rule applies to a transaction.
     *
     * @param transaction transaction being evaluated
     * @return true if the rule matches
     */
    boolean matches(Transaction transaction);

    /**
     * Determines rule evaluation order.
     *
     * @return priority, where lower numbers execute first
     */
    int priority();

    /**
     * Identifies the provider targeted by this rule.
     *
     * Validation rules may return null.
     *
     * @return target provider name
     */
    String targetProvider();

    /**
     * Returns a stable identifier for audit logging.
     *
     * @return unique rule identifier
     */
    String ruleId();
}