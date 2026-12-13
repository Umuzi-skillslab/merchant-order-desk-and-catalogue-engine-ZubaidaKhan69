package com.paynestsystem.risk;

/**
 * Represents the risk classification of a payment transaction.
 *
 * Risk levels are determined by BasicRiskEvaluator
 * using thresholds configured in RoutingConfig.
 */
public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH
}
