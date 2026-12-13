package com.paynestsystem.rules;

import com.paynestsystem.config.RoutingConfig;
import com.paynestsystem.domain.Transaction;

/**
 * Example rule based on bank / rail support (Capstone 3 — students maintain allow-lists).
 */
public class BankSupportRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public BankSupportRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {
        String bank = transaction.getBank();
        return config.getProviderABanks().contains(bank) || config.getProviderBBanks().contains(bank);
    }

    @Override
    public String targetProvider() {
        return null; // This rule does not specify a target provider, it just checks support
    }

    @Override
    public String ruleId() {
        return "BANK_SUPPORT";
    }
}
