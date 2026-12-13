package com.paynestsystem.routing;

import com.paynestsystem.providers.PaymentProvider;
import com.paynestsystem.risk.RiskLevel;

import java.util.List;
import java.util.Objects;

/**
 * Represents the outcome of a payment routing decision.
 *
 * Stores:
 * - Selected payment provider
 * - Routing explanation
 * - Applied rule identifiers
 * - Detailed rule evaluations
 * - Fallback status
 * - Risk classification
 * - Risk assessment reasons
 */
public class RouteDecision {

    private final PaymentProvider selectedProvider;
    private final String reason;
    private final List<String> appliedRules;
    private final List<RuleEvaluation> evaluatedRules;
    private final boolean fallbackUsed;
    private final RiskLevel riskLevel;
    private final List<String> riskReasons;

    /**
     * Backward-compatible constructor.
     */
    public RouteDecision(
            PaymentProvider selectedProvider,
            String reason,
            List<String> appliedRules,
            boolean fallbackUsed) {

        this(
                selectedProvider,
                reason,
                appliedRules,
                List.of(),
                fallbackUsed,
                null,
                List.of()
        );
    }

    /**
     * Complete routing decision constructor.
     */
    public RouteDecision(
            PaymentProvider selectedProvider,
            String reason,
            List<String> appliedRules,
            List<RuleEvaluation> evaluatedRules,
            boolean fallbackUsed,
            RiskLevel riskLevel,
            List<String> riskReasons) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Routing reason cannot be blank"
            );
        }

        this.selectedProvider = selectedProvider;
        this.reason = reason;

        this.appliedRules = List.copyOf(
                appliedRules == null
                        ? List.of()
                        : appliedRules
        );

        this.evaluatedRules = List.copyOf(
                evaluatedRules == null
                        ? List.of()
                        : evaluatedRules
        );

        this.fallbackUsed = fallbackUsed;
        this.riskLevel = riskLevel;

        this.riskReasons = List.copyOf(
                riskReasons == null
                        ? List.of()
                        : riskReasons
        );
    }

    public PaymentProvider getSelectedProvider() {
        return selectedProvider;
    }

    public String getReason() {
        return reason;
    }

    public List<String> getAppliedRules() {
        return appliedRules;
    }

    public List<RuleEvaluation> getEvaluatedRules() {
        return evaluatedRules;
    }

    public boolean isFallbackUsed() {
        return fallbackUsed;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public List<String> getRiskReasons() {
        return riskReasons;
    }
}