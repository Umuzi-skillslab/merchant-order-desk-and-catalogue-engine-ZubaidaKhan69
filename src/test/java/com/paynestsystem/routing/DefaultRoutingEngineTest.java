package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.providers.ProviderA;
import com.paynestsystem.providers.ProviderB;
import com.paynestsystem.rules.LowAmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
import com.paynestsystem.rules.HighAmountRoutingRule;
import com.paynestsystem.rules.RoutingRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRoutingEngineTest {

    @Test
    void shouldRouteLowAmountTransactionToProviderA() {

        RoutingConfig config =
                new RoutingConfig();

        config.setProviderABanks(
                Set.of("FNB", "ABSA")
        );

        config.setProviderBBanks(
                Set.of(
                        "CAPITEC",
                        "NEDBANK",
                        "STANDARDBANK"
                )
        );

        List<RoutingRule> rules =
                List.of(
                        new BankSupportRule(1, config),
                        new LowAmountRoutingRule(2, config),
                        new HighAmountRoutingRule(3, config),
                        new FallbackRule(4)
                );

        List<PaymentProvider> providers =
                List.of(
                        new ProviderA(true),
                        new ProviderB(true)
                );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        providers,
                        config
                );

        Transaction transaction =
                new Transaction(
                        new BigDecimal("500.00"),
                        "FNB",
                        Instant.now()
                );

        RouteDecision decision =
                engine.route(transaction);

        assertNotNull(
                decision.getSelectedProvider()
        );

        assertEquals(
                "ProviderA",
                decision
                        .getSelectedProvider()
                        .getProviderName()
        );

        assertFalse(
                decision.isFallbackUsed()
        );

        assertEquals(List.of("BANK_SUPPORT", "LOW_AMOUNT"), decision.getAppliedRules());
    }

    @Test
    void shouldRejectUnsupportedBank() {

        RoutingConfig config =
                new RoutingConfig();

        config.setProviderABanks(
                Set.of("FNB", "ABSA")
        );

        config.setProviderBBanks(
                Set.of(
                        "CAPITEC",
                        "NEDBANK",
                        "STANDARDBANK"
                )
        );

        List<RoutingRule> rules =
                List.of(
                        new BankSupportRule(1, config),
                        new LowAmountRoutingRule(2, config),
                        new HighAmountRoutingRule(3, config),
                        new FallbackRule(4)
                );

        List<PaymentProvider> providers =
                List.of(
                        new ProviderA(true),
                        new ProviderB(true)
                );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        providers,
                        config
                );

        Transaction transaction =
                new Transaction(
                        new BigDecimal("500.00"),
                        "UNKNOWN_BANK",
                        Instant.now()
                );

        RouteDecision decision =
                engine.route(transaction);

        assertNull(
                decision.getSelectedProvider()
        );

        assertFalse(
                decision.isFallbackUsed()
        );

        assertTrue(
                decision.getReason()
                        .contains(
                                "Unsupported bank"
                        )
        );
    }

    @Test
    void shouldReturnNoProviderWhenNoEligibleFallbackExists() {

        RoutingConfig config =
                new RoutingConfig();

        config.setProviderABanks(
                Set.of("FNB", "ABSA")
        );

        config.setProviderBBanks(
                Set.of(
                        "CAPITEC",
                        "NEDBANK",
                        "STANDARDBANK"
                )
        );

        List<RoutingRule> rules =
                List.of(
                        new BankSupportRule(1, config),
                        new LowAmountRoutingRule(2, config),
                        new HighAmountRoutingRule(3, config),
                        new FallbackRule(4)
                );

        List<PaymentProvider> providers =
                List.of(
                        new ProviderA(false),
                        new ProviderB(true)
                );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        providers,
                        config
                );

        Transaction transaction =
                new Transaction(
                        new BigDecimal("500.00"),
                        "FNB",
                        Instant.now()
                );

        RouteDecision decision =
                engine.route(transaction);

        assertNull(
                decision.getSelectedProvider()
        );

        assertEquals(
                "No available providers for routing.",
                decision.getReason()
        );

        assertFalse(
                decision.isFallbackUsed()
        );
    }

    @Test
    void shouldUseFallbackWhenAlternativeProviderSupportsBank() {

        RoutingConfig config = new RoutingConfig();
        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new LowAmountRoutingRule(2, config),
                new HighAmountRoutingRule(3, config),
                new FallbackRule(4)
        );

        List<PaymentProvider> providers = List.of(
                new ProviderA(false), // Unavailable
                new ProviderB(true)   // Available
        );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(rules, providers, config);

        Transaction transaction = new Transaction(
                new BigDecimal("500.00"),
                "FNB",
                Instant.now()
        );

        RouteDecision decision = engine.route(transaction);

        assertNotNull(decision.getSelectedProvider());

        assertEquals("ProviderB", decision.getSelectedProvider().getProviderName());

        assertTrue(decision.isFallbackUsed());

        assertTrue(decision.getAppliedRules().contains("FALLBACK"));

        assertEquals(List.of("BANK_SUPPORT", "LOW_AMOUNT", "FALLBACK"), decision.getAppliedRules());
    }

    @Test
    void shouldRecordAppliedRulesForPrimaryRouting() {

        RoutingConfig config = new RoutingConfig();
        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("CAPITEC"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new LowAmountRoutingRule(2, config),
                new HighAmountRoutingRule(3, config),
                new FallbackRule(4)
        );

        List<PaymentProvider> providers = List.of(
                new ProviderA(true), // Available
                new ProviderB(true)   // Available
        );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(rules, providers, config);

        Transaction transaction = new Transaction(
                new BigDecimal("500.00"),
                "FNB",
                Instant.now()
        );

        RouteDecision decision = engine.route(transaction);

        assertEquals(List.of("BANK_SUPPORT", "LOW_AMOUNT"), decision.getAppliedRules());

        assertFalse(decision.getAppliedRules().contains("FALLBACK"));
    }

    @Test
    void shouldFallBackToProviderAWhenPreferredProviderDoesNotSupportBank() {
        RoutingConfig config = new RoutingConfig();
        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("CAPITEC"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new LowAmountRoutingRule(2, config),
                new HighAmountRoutingRule(3, config),
                new FallbackRule(4)
        );

        List<PaymentProvider> providers = List.of(
                new ProviderA(true), // Available
                new ProviderB(true)   // Available
        );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(rules, providers, config);

        Transaction transaction = new Transaction(
                new BigDecimal("1000.00"),
                "FNB",
                Instant.now()
        );

        RouteDecision decision = engine.route(transaction);

        assertNotNull(
                decision.getSelectedProvider()
        );

        assertEquals("ProviderA", decision.getSelectedProvider().getProviderName());

        assertTrue(decision.isFallbackUsed());

        assertTrue(
                decision.getAppliedRules().contains("FALLBACK")
        );

        assertEquals(List.of("BANK_SUPPORT", "HIGH_AMOUNT", "FALLBACK"), decision.getAppliedRules());
    }

    @Test
    void shouldRouteHighAmountTransactionToProviderB() {
        RoutingConfig config = new RoutingConfig();
        config.setProviderABanks(Set.of("FNB"));
        config.setProviderBBanks(Set.of("FNB"));

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new LowAmountRoutingRule(2, config),
                new HighAmountRoutingRule(3, config),
                new FallbackRule(4)
        );

        List<PaymentProvider> providers = List.of(
                new ProviderA(true), // Available
                new ProviderB(true)   // Available
        );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(rules, providers, config);

        Transaction transaction = new Transaction(
                new BigDecimal("10000.00"),
                "FNB",
                Instant.now()
        );

        RouteDecision decision = engine.route(transaction);

        assertNotNull(
                decision.getSelectedProvider()
        );

        assertEquals("ProviderB", decision.getSelectedProvider().getProviderName());

        assertFalse(
                decision.isFallbackUsed()
        );

        assertEquals(List.of("BANK_SUPPORT", "HIGH_AMOUNT"), decision.getAppliedRules());
     }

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
        
        List<PaymentProvider> providers = List.of(
                new ProviderA(true), // Available
                new ProviderB(true)   // Available
        );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(rules, providers, config);

        Transaction transaction = new Transaction(
                new BigDecimal("500.00"),
                "FNB",
                Instant.now()
        );

        RouteDecision decision = engine.route(transaction);

        assertNotNull(decision.getSelectedProvider());

        assertEquals("ProviderA", decision.getSelectedProvider().getProviderName());
     }
}