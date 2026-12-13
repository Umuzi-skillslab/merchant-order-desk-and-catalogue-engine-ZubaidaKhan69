package com.paynestsystem.rules;

import com.paynestsystem.domain.Transaction;
import com.paynestsystem.providers.PaymentProvider;

import java.util.List;
import java.util.Objects;

/**
 * Handles fallback routing when the preferred provider
 * cannot process a transaction.
 *
 * Fallback is permitted only when an alternative provider:
 * - Is different from the primary provider
 * - Is available
 * - Supports the transaction's bank
 */
public class FallbackRule extends AbstractRoutingRule {

    public FallbackRule(int priority) {
        super(priority);
    }

    /**
     * Fallback requires additional routing context.
     *
     * The standard matches method does not have enough
     * information to determine fallback eligibility.
     */
    @Override
    public boolean matches(Transaction transaction) {
        return false;
    }

    /**
     * Checks whether an eligible fallback provider exists.
     */
    public boolean matches(
            Transaction transaction,
            String primaryProvider,
            List<PaymentProvider> providers,
            RoutingBankSupport bankSupport) {

        return selectProvider(
                transaction,
                primaryProvider,
                providers,
                bankSupport
        ) != null;
    }

    /**
     * Selects the first eligible alternative provider.
     */
    public PaymentProvider selectProvider(
            Transaction transaction,
            String primaryProvider,
            List<PaymentProvider> providers,
            RoutingBankSupport bankSupport) {

        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null"
        );

        Objects.requireNonNull(
                providers,
                "Providers cannot be null"
        );

        Objects.requireNonNull(
                bankSupport,
                "Bank support checker cannot be null"
        );

        for (PaymentProvider provider : providers) {

            if (provider.getProviderName().equals(primaryProvider)) {
                continue;
            }

            if (!provider.isAvailable()) {
                continue;
            }

            if (!bankSupport.supports(
                    provider.getProviderName(),
                    transaction.getBank())) {
                continue;
            }

            return provider;
        }

        return null;
    }

    @Override
    public String targetProvider() {
        return null;
    }

    @Override
    public String ruleId() {
        return "FALLBACK";
    }

    /**
     * Checks whether a provider supports a bank.
     */
    @FunctionalInterface
    public interface RoutingBankSupport {

        boolean supports(
                String providerName,
                String bank
        );
    }
}