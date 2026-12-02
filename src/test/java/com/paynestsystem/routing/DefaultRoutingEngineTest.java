package com.paynestsystem.routing;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.providers.ProviderA;
import com.paynestsystem.providers.ProviderB;
import com.paynestsystem.rules.AmountRoutingRule;
import com.paynestsystem.rules.BankSupportRule;
import com.paynestsystem.rules.FallbackRule;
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
                        new AmountRoutingRule(2, config),
                        new FallbackRule(3)
                );

        List<PaymentProvider> providers =
                List.of(
                        new ProviderA(true),
                        new ProviderB(true)
                );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        providers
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
                        new AmountRoutingRule(2, config),
                        new FallbackRule(3)
                );

        List<PaymentProvider> providers =
                List.of(
                        new ProviderA(true),
                        new ProviderB(true)
                );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        providers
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
    void shouldUseFallbackWhenProviderAUnavailable() {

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
                        new AmountRoutingRule(2, config),
                        new FallbackRule(3)
                );

        List<PaymentProvider> providers =
                List.of(
                        new ProviderA(false),
                        new ProviderB(true)
                );

        DefaultRoutingEngine engine =
                new DefaultRoutingEngine(
                        rules,
                        providers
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
                "ProviderB",
                decision
                        .getSelectedProvider()
                        .getProviderName()
        );

        assertTrue(
                decision.isFallbackUsed()
        );
    }
}