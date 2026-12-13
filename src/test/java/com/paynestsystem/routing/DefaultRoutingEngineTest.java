package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.providers.ProviderA;
import com.paynestsystem.providers.ProviderB;
import com.paynestsystem.risk.RiskLevel;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.HighAmountRoutingRule;
import com.paynestsystem.rules.LowAmountRoutingRule;
import com.paynestsystem.rules.RoutingRule;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRoutingEngineTest {

    /*
     * Helper method to create the standard routing rules.
     */
    private List<RoutingRule> createRules(RoutingConfig config) {

        return List.of(
                new BankSupportRule(1, config),
                new LowAmountRoutingRule(2, config),
                new HighAmountRoutingRule(3, config),
                new FallbackRule(4)
        );
    }

    /*
     * Helper method to create a transaction.
     */
    private Transaction createTransaction(
            String amount,
            String bank) {

        return new Transaction(
                new BigDecimal(amount),
                bank,
                Instant.now()
        );
    }

    /*
     * TEST 1: Low amount routing.
     */
    @Test
    void shouldRouteLowAmountTransactionToProviderA() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB", "ABSA"));

        config.setProviderBBanks(
                Set.of("CAPITEC", "NEDBANK", "STANDARDBANK")
        );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertNotNull(decision.getSelectedProvider());

        assertEquals(
                "ProviderA",
                decision.getSelectedProvider().getProviderName()
        );

        assertFalse(decision.isFallbackUsed());

        assertEquals(
                List.of("BANK_SUPPORT", "LOW_AMOUNT"),
                decision.getAppliedRules()
        );
    }

    /*
     * TEST 2: Unsupported bank.
     */
    @Test
    void shouldRejectUnsupportedBank() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB", "ABSA"));

        config.setProviderBBanks(
                Set.of("CAPITEC", "NEDBANK", "STANDARDBANK")
        );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(
                        createTransaction("500.00", "UNKNOWN_BANK")
                );

        assertNull(decision.getSelectedProvider());

        assertFalse(decision.isFallbackUsed());

        assertTrue(
                decision.getReason().contains("Unsupported bank")
        );
    }

    /*
     * TEST 3: No eligible fallback.
     */
    @Test
    void shouldReturnNoProviderWhenNoEligibleFallbackExists() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB", "ABSA"));

        config.setProviderBBanks(
                Set.of("CAPITEC", "NEDBANK", "STANDARDBANK")
        );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(false),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertNull(decision.getSelectedProvider());

        assertEquals(
                "No available providers for routing.",
                decision.getReason()
        );

        assertFalse(decision.isFallbackUsed());
    }

    /*
     * TEST 4: Successful fallback to ProviderB.
     */
    @Test
    void shouldUseFallbackWhenAlternativeProviderSupportsBank() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(false),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertNotNull(decision.getSelectedProvider());

        assertEquals(
                "ProviderB",
                decision.getSelectedProvider().getProviderName()
        );

        assertTrue(decision.isFallbackUsed());

        assertEquals(
                List.of(
                        "BANK_SUPPORT",
                        "LOW_AMOUNT",
                        "FALLBACK"
                ),
                decision.getAppliedRules()
        );
    }

    /*
     * TEST 5: Applied rules for primary routing.
     */
    @Test
    void shouldRecordAppliedRulesForPrimaryRouting() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("CAPITEC"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertEquals(
                List.of("BANK_SUPPORT", "LOW_AMOUNT"),
                decision.getAppliedRules()
        );

        assertFalse(
                decision.getAppliedRules().contains("FALLBACK")
        );
    }

    /*
     * TEST 6: Fallback to ProviderA.
     */
    @Test
    void shouldFallBackToProviderAWhenPreferredProviderDoesNotSupportBank() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("CAPITEC"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("1000.00", "FNB"));

        assertNotNull(decision.getSelectedProvider());

        assertEquals(
                "ProviderA",
                decision.getSelectedProvider().getProviderName()
        );

        assertTrue(decision.isFallbackUsed());

        assertEquals(
                List.of(
                        "BANK_SUPPORT",
                        "HIGH_AMOUNT",
                        "FALLBACK"
                ),
                decision.getAppliedRules()
        );
    }

    /*
     * TEST 7: High amount routing.
     */
    @Test
    void shouldRouteHighAmountTransactionToProviderB() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("10000.00", "FNB"));

        assertNotNull(decision.getSelectedProvider());

        assertEquals(
                "ProviderB",
                decision.getSelectedProvider().getProviderName()
        );

        assertFalse(decision.isFallbackUsed());

        assertEquals(
                List.of("BANK_SUPPORT", "HIGH_AMOUNT"),
                decision.getAppliedRules()
        );
    }

    /*
     * TEST 8: Priority competition.
     */
    @Test
    void shouldUseHigherPriorityRuleWhenMultipleRulesMatch() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new TestRoutingRule(2, "ProviderA", "RULE_A"),
                new TestRoutingRule(3, "ProviderB", "RULE_B")
        );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertNotNull(decision.getSelectedProvider());

        assertEquals(
                "ProviderA",
                decision.getSelectedProvider().getProviderName()
        );

        assertTrue(
                decision.getEvaluatedRules().stream()
                        .anyMatch(rule ->
                                rule.ruleId().equals("RULE_A")
                                        && rule.matched()
                                        && rule.selected())
        );

        assertTrue(
                decision.getEvaluatedRules().stream()
                        .anyMatch(rule ->
                                rule.ruleId().equals("RULE_B")
                                        && rule.matched()
                                        && !rule.selected())
        );
    }

    /*
     * TEST 9: Matched and unmatched rule evaluations.
     */
    @Test
    void shouldRecordMatchedAndUnmatchedRules() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertEquals(
                4,
                decision.getEvaluatedRules().size()
        );

        assertTrue(
                decision.getEvaluatedRules().stream()
                        .anyMatch(rule ->
                                rule.ruleId().equals("LOW_AMOUNT")
                                        && rule.matched()
                                        && rule.selected())
        );

        assertTrue(
                decision.getEvaluatedRules().stream()
                        .anyMatch(rule ->
                                rule.ruleId().equals("HIGH_AMOUNT")
                                        && !rule.matched())
        );
    }

    /*
     * TEST 10: Risk level and reasons.
     */
    @Test
    void shouldIncludeRiskLevelAndReasonsInDecision() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("10000.00", "FNB"));

        assertEquals(
                RiskLevel.HIGH,
                decision.getRiskLevel()
        );

        assertFalse(decision.getRiskReasons().isEmpty());

        assertTrue(
                decision.getRiskReasons().get(0)
                        .contains("high-risk threshold")
        );
    }

    /*
     * TEST 11: Fallback rule selection.
     */
    @Test
    void shouldRecordFallbackRuleSelection() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(false),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(createTransaction("500.00", "FNB"));

        assertEquals(
                "ProviderB",
                decision.getSelectedProvider().getProviderName()
        );

        assertTrue(decision.isFallbackUsed());

        assertTrue(
                decision.getEvaluatedRules().stream()
                        .anyMatch(rule ->
                                rule.ruleId().equals("FALLBACK")
                                        && rule.matched()
                                        && rule.selected())
        );
    }

    /*
     * TEST 12: Risk assessment for unsupported banks.
     */
    @Test
    void shouldIncludeRiskAssessmentForUnsupportedBank() {

        RoutingConfig config = new RoutingConfig();

        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("CAPITEC"));

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        createRules(config),
                        List.of(
                                new ProviderA(true),
                                new ProviderB(true)
                        ),
                        config
                );

        RouteDecision decision =
                engine.route(
                        createTransaction("10000.00", "UNKNOWN_BANK")
                );

        assertNull(decision.getSelectedProvider());

        assertFalse(decision.isFallbackUsed());

        assertEquals(
                RiskLevel.HIGH,
                decision.getRiskLevel()
        );

        assertFalse(decision.getRiskReasons().isEmpty());
    }
}