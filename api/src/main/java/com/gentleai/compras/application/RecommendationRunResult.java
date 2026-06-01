package com.gentleai.compras.application;

import com.gentleai.compras.domain.ControlReportItem;
import com.gentleai.compras.domain.PurchaseRecommendation;
import java.util.List;

public record RecommendationRunResult(
        List<PurchaseRecommendation> recommendations,
        List<ControlReportItem> controlReport
) {
    public RecommendationRunResult {
        recommendations = List.copyOf(recommendations);
        controlReport = List.copyOf(controlReport);
    }
}
