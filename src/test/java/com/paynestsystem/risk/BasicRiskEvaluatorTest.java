package com.paynestsystem.risk;

import com.paynestsystem.domain.Transaction;
import org.junit.jupiter.api.Test;
import com.paynestsystem.config.RoutingConfig;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BasicRiskEvaluatorTest {

    private final RoutingConfig config = new RoutingConfig();

    private final BasicRiskEvaluator evaluator = new BasicRiskEvaluator(config);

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

    @Test
    void shouldTreatOneThousandAsMediumRisk() {

        Transaction transaction =
                new Transaction(
                        new BigDecimal("1000.00"),
                        "FNB",
                        Instant.now()
                );

        assertEquals(
                RiskLevel.MEDIUM,
                evaluator.evaluate(transaction)
        );
    }

    @Test
    void shouldTreatFiveThousandAsMediumRisk() {

        Transaction transaction =
                new Transaction(
                        new BigDecimal("5000.00"),
                        "FNB",
                        Instant.now()
                );

        assertEquals(
                RiskLevel.MEDIUM,
                evaluator.evaluate(transaction)
        );
    }

    @Test
    void shouldTreatFiveThousandAndOneAsHighRisk() {

        Transaction transaction =
                new Transaction(
                        new BigDecimal("5000.01"),
                        "FNB",
                        Instant.now()
                );

        assertEquals(
                RiskLevel.HIGH,
                evaluator.evaluate(transaction)
        );
    }
}