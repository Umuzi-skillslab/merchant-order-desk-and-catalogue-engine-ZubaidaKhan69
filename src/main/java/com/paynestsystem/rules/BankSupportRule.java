package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

import java.util.Objects;

/**
 * Validates whether a transaction's bank is supported
 * by at least one configured payment provider.
 *
 * This is a validation rule and does not select a provider.
 */
public class BankSupportRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public BankSupportRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = Objects.requireNonNull(
                config,
                "Routing configuration cannot be null"
        );
    }

    @Override
    public boolean matches(Transaction transaction) {

        String bank = transaction.getBank();

        return config.providerASupportsBank(bank)
                || config.providerBSupportsBank(bank);
    }

    @Override
    public String targetProvider() {
        return null;
    }

    @Override
    public String ruleId() {
        return "BANK_SUPPORT";
    }
}