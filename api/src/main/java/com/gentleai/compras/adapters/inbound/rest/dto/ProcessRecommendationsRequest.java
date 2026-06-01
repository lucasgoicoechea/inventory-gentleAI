package com.gentleai.compras.adapters.inbound.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProcessRecommendationsRequest(List<SkuItemRequest> items) {
    public ProcessRecommendationsRequest {
        items = items == null ? List.of() : List.copyOf(items);
    }

    public record SkuItemRequest(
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
    }
}
