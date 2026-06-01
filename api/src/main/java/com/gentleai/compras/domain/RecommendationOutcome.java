package com.gentleai.compras.domain;

public record RecommendationOutcome(
        boolean recommended,
        PurchaseRecommendation recommendation,
        NonRecommendationReason reason,
        ControlReportItem controlReportItem
) {
    public static RecommendationOutcome recommended(PurchaseRecommendation recommendation) {
        return new RecommendationOutcome(true, recommendation, null, null);
    }

    public static RecommendationOutcome notRecommended(SkuInput input, NonRecommendationReason reason, String field, Object receivedValue, String action) {
        return new RecommendationOutcome(
                false,
                null,
                reason,
                new ControlReportItem(
                        input == null ? null : input.sku(),
                        field,
                        reason,
                        receivedValue == null ? null : receivedValue.toString(),
                        action
                )
        );
    }
}
