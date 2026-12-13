package com.paynestsystem.risk;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Evaluates transaction risk using configurable thresholds.
 *
 * Provides both a risk level and human-readable reasons
 * explaining the classification.
 */
public class BasicRiskEvaluator implements RiskEvaluator {

    private final RoutingConfig config;

    public BasicRiskEvaluator(RoutingConfig config) {
        this.config = Objects.requireNonNull(
                config,
                "Routing configuration cannot be null"
        );
    }

    @Override
    public RiskLevel evaluate(Transaction transaction) {
        return assess(transaction).riskLevel();
    }

    public RiskAssessment assess(Transaction transaction) {

        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null"
        );

        BigDecimal amount = transaction.getAmount();

        if (amount.compareTo(config.getHighRiskThreshold()) > 0) {

            return new RiskAssessment(
                    RiskLevel.HIGH,
                    List.of(
                            "Amount exceeds high-risk threshold of "
                                    + config.getHighRiskThreshold()
                    )
            );
        }

        if (amount.compareTo(config.getMediumRiskThreshold()) >= 0) {

            return new RiskAssessment(
                    RiskLevel.MEDIUM,
                    List.of(
                            "Amount is within the medium-risk range"
                    )
            );
        }

        return new RiskAssessment(
                RiskLevel.LOW,
                List.of(
                        "Amount is below medium-risk threshold of "
                                + config.getMediumRiskThreshold()
                )
        );
    }
}