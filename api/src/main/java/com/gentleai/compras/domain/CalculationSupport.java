package com.gentleai.compras.domain;

import java.math.BigDecimal;

public record CalculationSupport(
        BigDecimal dailyDemand,
        int totalLeadDays,
        BigDecimal expectedConsumption,
        BigDecimal totalRequiredStock,
        BigDecimal baseSuggestedQuantity,
        BigDecimal lowerMultiple,
        BigDecimal upperMultiple,
        BigDecimal selectedMultiple,
        BigDecimal differencePercent,
        AdjustmentType adjustmentType
) {
}
