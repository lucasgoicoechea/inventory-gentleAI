package com.gentleai.compras.domain;

import java.math.BigDecimal;

public record SkuInput(
        String sku,
        String description,
        String family,
        String mainProvider,
        BigDecimal currentStock,
        BigDecimal targetStock,
        BigDecimal estimatedMonthlyDemand,
        Integer providerLeadDays,
        Integer internalLeadDays,
        Integer bundleUnit
) {
    public SkuInput withCurrentStock(BigDecimal value) {
        return new SkuInput(sku, description, family, mainProvider, value, targetStock, estimatedMonthlyDemand, providerLeadDays, internalLeadDays, bundleUnit);
    }

    public SkuInput withTargetStock(BigDecimal value) {
        return new SkuInput(sku, description, family, mainProvider, currentStock, value, estimatedMonthlyDemand, providerLeadDays, internalLeadDays, bundleUnit);
    }

    public SkuInput withEstimatedMonthlyDemand(BigDecimal value) {
        return new SkuInput(sku, description, family, mainProvider, currentStock, targetStock, value, providerLeadDays, internalLeadDays, bundleUnit);
    }

    public SkuInput withProviderLeadDays(Integer value) {
        return new SkuInput(sku, description, family, mainProvider, currentStock, targetStock, estimatedMonthlyDemand, value, internalLeadDays, bundleUnit);
    }

    public SkuInput withInternalLeadDays(Integer value) {
        return new SkuInput(sku, description, family, mainProvider, currentStock, targetStock, estimatedMonthlyDemand, providerLeadDays, value, bundleUnit);
    }

    public SkuInput withBundleUnit(Integer value) {
        return new SkuInput(sku, description, family, mainProvider, currentStock, targetStock, estimatedMonthlyDemand, providerLeadDays, internalLeadDays, value);
    }
}
