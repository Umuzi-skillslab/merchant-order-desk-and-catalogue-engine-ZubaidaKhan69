package com.paynestsystem.routing;

public class DecisionLogger {

    public void log(RouteDecision decision) {

        String providerName =
                decision.getSelectedProvider() == null
                        ? "NONE"
                        : decision
                            .getSelectedProvider()
                            .getProviderName();

        System.out.println("[ROUTING DECISION]");

        System.out.println(
                "Provider: " + providerName
        );

        System.out.println(
                "Reason: " + decision.getReason()
        );

        System.out.println(
                "Applied Rules: "
                        + decision.getAppliedRules()
        );

        System.out.println(
                "Fallback Used: "
                        + decision.isFallbackUsed()
        );
    }
}