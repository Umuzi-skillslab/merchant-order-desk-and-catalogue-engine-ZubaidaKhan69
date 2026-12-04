package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BasicRiskEvaluatorTest {

    private final BasicRiskEvaluator evaluator =
            new BasicRiskEvaluator();

    @Test
    void shouldReturnLowRiskForSmallAmounts() {

        Transaction transaction =
                new Transaction(
                        new BigDecimal("500.00"),
                        "FNB",
                        Instant.now()
                );

        assertEquals(
                RiskLevel.LOW,
                evaluator.evaluate(transaction)
        );
    }

    @Test
    void shouldReturnMediumRiskForMidRangeAmounts() {

        Transaction transaction =
                new Transaction(
                        new BigDecimal("2500.00"),
                        "FNB",
                        Instant.now()
                );

        assertEquals(
                RiskLevel.MEDIUM,
                evaluator.evaluate(transaction)
        );
    }

    @Test
    void shouldReturnHighRiskForLargeAmounts() {

        Transaction transaction =
                new Transaction(
                        new BigDecimal("10000.00"),
                        "FNB",
                        Instant.now()
                );

        assertEquals(
                RiskLevel.HIGH,
                evaluator.evaluate(transaction)
        );
    }
}