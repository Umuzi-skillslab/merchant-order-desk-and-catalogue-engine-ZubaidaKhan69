package com.paynestsystem.providers;

import com.paynestsystem.domain.Transaction;

/**
 * Placeholder provider A (Capstone 3 — replace with real API client, timeouts, retries).
 */
public class ProviderA extends BasePaymentProvider {

    public ProviderA(boolean available) {
        super("ProviderA", available);
    }

    @Override
    public boolean process(Transaction transaction) {
        if (!isAvailable()) {
            return false;
        }
        return true; // Simulate successful processing for demonstration purposes
    }
}
