package com.paynestsystem.routing;

import com.paynestsystem.providers.ProviderA;
import com.paynestsystem.risk.RiskLevel;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RouteDecisionTest {

    @Test
    void shouldStoreDecisionDataCorrectly() {

        RouteDecision decision = new RouteDecision(
                new ProviderA(true),
                "Test reason",
                List.of("BANK_SUPPORT"),
                true
        );

        assertEquals(
                "ProviderA",
                decision.getSelectedProvider().getProviderName()
        );

        assertEquals(
                "Test reason",
                decision.getReason()
        );

        assertTrue(decision.isFallbackUsed());

        assertEquals(
                List.of("BANK_SUPPORT"),
                decision.getAppliedRules()
        );
    }

    @Test
    void shouldDefensivelyCopyAppliedRules() {

        List<String> rules = new ArrayList<>();
        rules.add("BANK_SUPPORT");

        RouteDecision decision = new RouteDecision(
                null,
                "Reason",
                rules,
                false
        );

        rules.add("LOW_AMOUNT");

        assertEquals(
                List.of("BANK_SUPPORT"),
                decision.getAppliedRules()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> decision.getAppliedRules().add("FALLBACK")
        );
    }

    @Test
    void shouldStoreRiskLevelAndReasons() {

        RouteDecision decision = new RouteDecision(
                new ProviderA(true),
                "Risk assessed",
                List.of("BANK_SUPPORT"),
                List.of(),
                false,
                RiskLevel.HIGH,
                List.of("Amount exceeds high-risk threshold")
        );

        assertEquals(
                RiskLevel.HIGH,
                decision.getRiskLevel()
        );

        assertEquals(
                List.of("Amount exceeds high-risk threshold"),
                decision.getRiskReasons()
        );
    }

    @Test
    void shouldDefensivelyCopyRiskReasons() {

        List<String> reasons = new ArrayList<>();
        reasons.add("Amount exceeds threshold");

        RouteDecision decision = new RouteDecision(
                null,
                "Risk assessed",
                List.of(),
                List.of(),
                false,
                RiskLevel.HIGH,
                reasons
        );

        reasons.add("Additional risk reason");

        assertEquals(
                List.of("Amount exceeds threshold"),
                decision.getRiskReasons()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> decision.getRiskReasons()
                        .add("Modified reason")
        );
    }

    @Test
    void shouldStoreRuleEvaluations() {

        RuleEvaluation bankRule = new RuleEvaluation(
                "BANK_SUPPORT",
                true,
                false,
                "Bank supported"
        );

        RuleEvaluation amountRule = new RuleEvaluation(
                "LOW_AMOUNT",
                true,
                true,
                "Selected ProviderA"
        );

        RouteDecision decision = new RouteDecision(
                new ProviderA(true),
                "Rule selected ProviderA",
                List.of("BANK_SUPPORT", "LOW_AMOUNT"),
                List.of(bankRule, amountRule),
                false,
                RiskLevel.LOW,
                List.of("Amount below medium-risk threshold")
        );

        assertEquals(
                2,
                decision.getEvaluatedRules().size()
        );

        assertEquals(
                "BANK_SUPPORT",
                decision.getEvaluatedRules().get(0).ruleId()
        );

        assertTrue(
                decision.getEvaluatedRules().get(1).selected()
        );
    }

    @Test
    void shouldDefensivelyCopyRuleEvaluations() {

        List<RuleEvaluation> evaluations = new ArrayList<>();

        evaluations.add(
                new RuleEvaluation(
                        "BANK_SUPPORT",
                        true,
                        false,
                        "Bank supported"
                )
        );

        RouteDecision decision = new RouteDecision(
                null,
                "Audit recorded",
                List.of("BANK_SUPPORT"),
                evaluations,
                false,
                RiskLevel.LOW,
                List.of("Low risk")
        );

        evaluations.add(
                new RuleEvaluation(
                        "HIGH_AMOUNT",
                        false,
                        false,
                        "Rule did not match"
                )
        );

        assertEquals(
                1,
                decision.getEvaluatedRules().size()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> decision.getEvaluatedRules().clear()
        );
    }

    @Test
    void shouldRejectBlankRoutingReason() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new RouteDecision(
                        null,
                        "",
                        List.of(),
                        false
                )
        );
    }

    @Test
    void shouldRejectNullRoutingReason() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new RouteDecision(
                        null,
                        null,
                        List.of(),
                        false
                )
        );
    }
}