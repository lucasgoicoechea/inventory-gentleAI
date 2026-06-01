package com.gentleai.compras.application;

import com.gentleai.compras.domain.ControlReportItem;
import com.gentleai.compras.domain.PurchaseRecommendation;
import com.gentleai.compras.domain.PurchaseRecommendationService;
import com.gentleai.compras.domain.RecommendationOutcome;
import java.util.ArrayList;
import java.util.List;

public class GeneratePurchaseRecommendationsUseCase {

    private final PurchaseRecommendationService recommendationService;

    public GeneratePurchaseRecommendationsUseCase() {
        this(new PurchaseRecommendationService());
    }

    public GeneratePurchaseRecommendationsUseCase(PurchaseRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    public RecommendationRunResult generate(GenerateRecommendationsCommand command) {
        List<PurchaseRecommendation> recommendations = new ArrayList<>();
        List<ControlReportItem> controlReport = new ArrayList<>();

        for (var row : command.rows()) {
            RecommendationOutcome outcome = recommendationService.recommend(row);
            if (outcome.recommended()) {
                recommendations.add(outcome.recommendation());
            } else {
                controlReport.add(outcome.controlReportItem());
            }
        }

        return new RecommendationRunResult(recommendations, controlReport);
    }
}
