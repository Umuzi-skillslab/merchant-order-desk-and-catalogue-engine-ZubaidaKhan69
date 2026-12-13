package com.paynestsystem.routing;

import java.util.Objects;

/**
 * Logs routing decisions for audit and debugging purposes.
 */
public class DecisionLogger {

    public void log(RouteDecision decision) {

        Objects.requireNonNull(
                decision,
                "Route decision cannot be null"
        );

        String providerName =
                decision.getSelectedProvider() == null
                        ? "NONE"
                        : decision.getSelectedProvider()
                                .getProviderName();

        System.out.println("[ROUTING DECISION]");

        System.out.println(
                "Provider: " + providerName
        );

        System.out.println(
                "Reason: " + decision.getReason()
        );

        System.out.println(
                "Applied Rules: " + decision.getAppliedRules()
        );

        System.out.println(
                "Fallback Used: " + decision.isFallbackUsed()
        );

        System.out.println(
                "Risk Level: " + decision.getRiskLevel()
        );

        System.out.println(
                "Risk Reasons: " + decision.getRiskReasons()
        );

        System.out.println("Rule Evaluations:");

        for (RuleEvaluation evaluation : decision.getEvaluatedRules()) {

            System.out.println(
                    evaluation.ruleId()
                            + " | Matched: " + evaluation.matched()
                            + " | Selected: " + evaluation.selected()
                            + " | Reason: " + evaluation.reason()
            );
        }
    }
}