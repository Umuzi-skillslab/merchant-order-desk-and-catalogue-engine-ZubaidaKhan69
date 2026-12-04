package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;

import java.math.BigDecimal;

/**
 * Minimal risk evaluator (Capstone 3 — students add rules and scoring).
 */
public class BasicRiskEvaluator implements RiskEvaluator {

    private static final BigDecimal MEDIUM_THRESHOLD = new BigDecimal("1000.00");

    private static final BigDecimal HIGH_THRESHOLD = new BigDecimal("5000.00");

    @Override
    public RiskLevel evaluate(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();
        
        if (amount.compareTo(HIGH_THRESHOLD) > 0) {
            return RiskLevel.HIGH;
        } else if (amount.compareTo(MEDIUM_THRESHOLD) >= 0) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
