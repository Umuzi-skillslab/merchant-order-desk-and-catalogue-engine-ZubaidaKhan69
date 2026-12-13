package com.paynestsystem.config;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Central configuration for payment routing and risk evaluation.
 *
 * Defines:
 * - Routing amount thresholds
 * - Risk classification thresholds
 * - Provider bank support
 * - Preferred providers
 */
public class RoutingConfig {

    private BigDecimal lowAmountThreshold;
    private BigDecimal mediumRiskThreshold;
    private BigDecimal highRiskThreshold;

    private Set<String> providerABanks;
    private Set<String> providerBBanks;

    private String lowAmountProvider;
    private String highAmountProvider;

    public RoutingConfig() {

        this.lowAmountThreshold = new BigDecimal("1000.00");
        this.mediumRiskThreshold = new BigDecimal("1000.00");
        this.highRiskThreshold = new BigDecimal("5000.00");

        this.providerABanks = new HashSet<>();
        this.providerBBanks = new HashSet<>();

        this.lowAmountProvider = "ProviderA";
        this.highAmountProvider = "ProviderB";
    }

    public BigDecimal getLowAmountThreshold() {
        return lowAmountThreshold;
    }

    public void setLowAmountThreshold(BigDecimal threshold) {

        validateNonNegative(threshold);

        this.lowAmountThreshold = threshold;
    }

    public BigDecimal getMediumRiskThreshold() {
        return mediumRiskThreshold;
    }

    public void setMediumRiskThreshold(BigDecimal threshold) {

        validateNonNegative(threshold);

        if (threshold.compareTo(highRiskThreshold) > 0) {
            throw new IllegalArgumentException(
                    "Medium-risk threshold cannot exceed high-risk threshold"
            );
        }

        this.mediumRiskThreshold = threshold;
    }

    public BigDecimal getHighRiskThreshold() {
        return highRiskThreshold;
    }

    public void setHighRiskThreshold(BigDecimal threshold) {

        validateNonNegative(threshold);

        if (threshold.compareTo(mediumRiskThreshold) < 0) {
            throw new IllegalArgumentException(
                    "High-risk threshold cannot be below medium-risk threshold"
            );
        }

        this.highRiskThreshold = threshold;
    }

    private void validateNonNegative(BigDecimal value) {

        Objects.requireNonNull(
                value,
                "Threshold cannot be null"
        );

        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Threshold cannot be negative"
            );
        }
    }

    public Set<String> getProviderABanks() {
        return Set.copyOf(providerABanks);
    }

    public void setProviderABanks(Set<String> banks) {

        this.providerABanks = new HashSet<>(
                Objects.requireNonNull(banks)
        );
    }

    public Set<String> getProviderBBanks() {
        return Set.copyOf(providerBBanks);
    }

    public void setProviderBBanks(Set<String> banks) {

        this.providerBBanks = new HashSet<>(
                Objects.requireNonNull(banks)
        );
    }

    public boolean providerASupportsBank(String bank) {
        return providerABanks.contains(bank);
    }

    public boolean providerBSupportsBank(String bank) {
        return providerBBanks.contains(bank);
    }

    /**
     * Checks whether a named provider supports a bank.
     */
    public boolean providerSupportsBank(
            String providerName,
            String bank) {

        return switch (providerName) {

            case "ProviderA" ->
                    providerASupportsBank(bank);

            case "ProviderB" ->
                    providerBSupportsBank(bank);

            default -> false;
        };
    }

    public String getLowAmountProvider() {
        return lowAmountProvider;
    }

    public void setLowAmountProvider(String providerName) {

        if (providerName == null || providerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Low-amount provider cannot be blank"
            );
        }

        this.lowAmountProvider = providerName;
    }

    public String getHighAmountProvider() {
        return highAmountProvider;
    }

    public void setHighAmountProvider(String providerName) {

        if (providerName == null || providerName.isBlank()) {
            throw new IllegalArgumentException(
                    "High-amount provider cannot be blank"
            );
        }

        this.highAmountProvider = providerName;
    }
}