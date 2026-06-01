package com.gentleai.compras.domain;

public record ControlReportItem(
        String sku,
        String field,
        NonRecommendationReason reason,
        String receivedValue,
        String suggestedAction
) {
}
