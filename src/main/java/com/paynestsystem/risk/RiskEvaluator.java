package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;

/**
 * Defines the contract for evaluating transaction risk.
 */
public interface RiskEvaluator {

    /**
     * Evaluates the risk level of a transaction.
     *
     * @param transaction transaction being assessed
     * @return LOW, MEDIUM, or HIGH risk level
     */
    RiskLevel evaluate(Transaction transaction);
}
