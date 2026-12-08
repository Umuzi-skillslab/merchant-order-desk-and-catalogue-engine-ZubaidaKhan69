package com.paynestsystem.config;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * routing configuration.
 */
public class RoutingConfig {

    private BigDecimal lowAmountThreshold;
    private BigDecimal highRiskThreshold;
    private BigDecimal mediumRiskThreshold;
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

    public void setLowAmountThreshold(BigDecimal lowAmountThreshold) {
        this.lowAmountThreshold = lowAmountThreshold;
    }

    public BigDecimal getMediumRiskThreshold() {
        return mediumRiskThreshold;
    }

    public void setMediumRiskThreshold(BigDecimal mediumRiskThreshold) {
        this.mediumRiskThreshold = mediumRiskThreshold;
    }

    public BigDecimal getHighRiskThreshold() {
        return highRiskThreshold;
    }

    public void setHighRiskThreshold(BigDecimal highRiskThreshold) {
        this.highRiskThreshold = highRiskThreshold;
    }
    public Set<String> getProviderABanks() {
        return providerABanks;
    }

    public void setProviderABanks(Set<String> providerABanks) {
        this.providerABanks = new HashSet<>(providerABanks);
    }

    public Set<String> getProviderBBanks() {
        return providerBBanks;
    }

    public void setProviderBBanks(Set<String> providerBBanks) {
        this.providerBBanks = new HashSet<>(providerBBanks);
    }

    public boolean providerASupportsBank(String bank) {
        return providerABanks.contains(bank);
    }

    public boolean providerBSupportsBank(String bank) {
        return providerBBanks.contains(bank);
    }

    public String getLowAmountProvider() {
        return lowAmountProvider;
    }

    public void setLowAmountProvider(String lowAmountProvider) {
        this.lowAmountProvider = lowAmountProvider;
    }

    public String getHighAmountProvider() {
        return highAmountProvider;
    }

    public void setHighAmountProvider(String highAmountProvider) {
        this.highAmountProvider = highAmountProvider;
    }
}



