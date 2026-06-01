package com.gentleai.compras.domain;

import java.math.BigDecimal;

public record PurchaseRecommendation(
        String sku,
        String description,
        String family,
        String mainProvider,
        BigDecimal finalSuggestedQuantity,
        RecommendationStatus status,
        String reason,
        CalculationSupport support
) {
}
