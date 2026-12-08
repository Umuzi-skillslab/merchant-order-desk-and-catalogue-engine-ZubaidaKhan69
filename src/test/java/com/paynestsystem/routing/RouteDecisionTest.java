package com.paynestsystem.routing;

import com.paynestsystem.providers.ProviderA;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RouteDecisionTest {
    
    @Test
    void shouldStoreDecisionDataCorrectly() {

        RouteDecision decision =
                new RouteDecision(
                        new ProviderA(true),
                        "Test reason",
                        List.of("BankSupportRule"),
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

        assertTrue(
                decision.isFallbackUsed()
        );

        assertEquals(
                List.of("BankSupportRule"),
                decision.getAppliedRules()
        );
    }

    @Test
    void shouldDefensivelyCopyAppliedRules() {
        List<String> rules = new ArrayList<>();
        rules.add("BankSupportRule");

        RouteDecision decision =
                new RouteDecision(
                        null,
                        "Reason",
                        rules,
                        false
                );

                rules.add("AmountRoutingRule");

                assertEquals(
                        List.of("BankSupportRule"),
                        decision.getAppliedRules()
                );
        assertThrows(
                UnsupportedOperationException.class,
                () -> decision.getAppliedRules().add("FallbackRule")
        );
    }

}
