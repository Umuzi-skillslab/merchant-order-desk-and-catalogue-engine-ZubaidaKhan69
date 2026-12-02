package com.paynestsystem.providers;

import com.paynestsystem.domain.Transaction;

/**
 * Placeholder provider B (Capstone 3 — replace with real API client, timeouts, retries).
 */
public class ProviderB extends BasePaymentProvider {

    public ProviderB(boolean available) {
        super("ProviderB", available);
    }

    @Override
    public boolean process(Transaction transaction) {
        if (!isAvailable()) {
            return false;
        }
        return true;
    }
}
