package com.paynestsystem.routing;

import java.util.Objects;

/**
 * Represents the evaluation result of a routing rule.
 *
 * Records:
 * - The rule identifier
 * - Whether the rule matched
 * - Whether the rule selected a provider
 * - The reason for the evaluation outcome
 */
public record RuleEvaluation(
        String ruleId,
        boolean matched,
        boolean selected,
        String reason
) {

    public RuleEvaluation {

        Objects.requireNonNull(
                ruleId,
                "Rule ID cannot be null"
        );

        Objects.requireNonNull(
                reason,
                "Evaluation reason cannot be null"
        );

        if (ruleId.isBlank()) {
            throw new IllegalArgumentException(
                    "Rule ID cannot be blank"
            );
        }

        if (selected && !matched) {
            throw new IllegalArgumentException(
                    "A rule cannot select a provider without matching"
            );
        }
    }
}