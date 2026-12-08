package com.paynestsystem.risk;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

import java.math.BigDecimal;

/**
 * Minimal risk evaluator (Capstone 3 — students add rules and scoring).
 */
public class BasicRiskEvaluator implements RiskEvaluator {

    private final RoutingConfig config;

    public BasicRiskEvaluator(RoutingConfig config) {
        this.config = config;
    }

    @Override
    public RiskLevel evaluate(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();

        if (amount.compareTo(config.getHighRiskThreshold()) > 0) {
            return RiskLevel.HIGH;

        } else if (amount.compareTo(config.getMediumRiskThreshold()) >= 0) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
