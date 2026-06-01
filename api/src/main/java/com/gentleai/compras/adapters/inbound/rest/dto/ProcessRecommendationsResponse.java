package com.gentleai.compras.adapters.inbound.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProcessRecommendationsResponse(
        List<RecommendationResponse> recommendations,
        List<RecommendationGroupResponse> groups,
        List<ControlReportItemResponse> controlReport
) {
    public record RecommendationResponse(
            String sku,
            String description,
            String family,
            String provider,
            BigDecimal finalSuggestedQuantity,
            String status,
            String reason,
            CalculationSupportResponse support
    ) {
    }

    public record CalculationSupportResponse(
            BigDecimal dailyDemand,
            int totalLeadDays,
            BigDecimal expectedConsumption,
            BigDecimal totalRequiredStock,
            BigDecimal baseSuggestedQuantity,
            BigDecimal lowerMultiple,
            BigDecimal upperMultiple,
            BigDecimal selectedMultiple,
            BigDecimal differencePercent,
            String adjustmentType
    ) {
    }

    public record RecommendationGroupResponse(
            String provider,
            String family,
            BigDecimal totalFinalQuantity,
            int normalCount,
            int warningCount,
            List<GroupItemResponse> items
    ) {
    }

    public record GroupItemResponse(
            String sku,
            String description,
            BigDecimal finalSuggestedQuantity,
            String status
    ) {
    }

    public record ControlReportItemResponse(
            String sku,
            String field,
            String reason,
            String receivedValue,
            String suggestedAction
    ) {
    }
}
