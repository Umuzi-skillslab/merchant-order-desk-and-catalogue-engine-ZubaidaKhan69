package com.paynestsystem.providers;

import com.paynestsystem.domain.Transaction;

/**
 * Shared placeholder for payment providers (Capstone 3 — extend with real behavior).
 */
public abstract class BasePaymentProvider implements PaymentProvider {

    private final String providerName;
    private final boolean available;

    protected BasePaymentProvider(String providerName, boolean available) {
        this.providerName = providerName;
        this.available = available;
    }
    @Override
    public String getProviderName() {
        return providerName;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public abstract boolean process(Transaction transaction);
}
