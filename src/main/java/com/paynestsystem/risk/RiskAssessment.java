package com.paynestsystem.risk;

import java.util.List;
import java.util.Objects;

/**
 * Represents the result of a transaction risk assessment.
 *
 * Contains:
 * - Risk classification
 * - Human-readable reasons explaining the classification
 */
public record RiskAssessment(
        RiskLevel riskLevel,
        List<String> reasons
) {

    public RiskAssessment {

        Objects.requireNonNull(
                riskLevel,
                "Risk level cannot be null"
        );

        Objects.requireNonNull(
                reasons,
                "Risk reasons cannot be null"
        );

        reasons = List.copyOf(reasons);
    }
}