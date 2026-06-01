package com.gentleai.compras.adapters.inbound.rest;

import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsRequest;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse.CalculationSupportResponse;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse.ControlReportItemResponse;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse.GroupItemResponse;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse.RecommendationGroupResponse;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse.RecommendationResponse;
import com.gentleai.compras.application.GenerateRecommendationsCommand;
import com.gentleai.compras.application.RecommendationRunResult;
import com.gentleai.compras.domain.CalculationSupport;
import com.gentleai.compras.domain.ControlReportItem;
import com.gentleai.compras.domain.PurchaseRecommendation;
import com.gentleai.compras.domain.RecommendationStatus;
import com.gentleai.compras.domain.SkuInput;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class PurchaseRecommendationRestMapper {

    GenerateRecommendationsCommand toCommand(ProcessRecommendationsRequest request) {
        List<SkuInput> rows = request.items().stream()
                .map(item -> new SkuInput(
                        item.sku(),
                        item.description(),
                        item.family(),
                        item.mainProvider(),
                        item.currentStock(),
                        item.targetStock(),
                        item.estimatedMonthlyDemand(),
                        item.providerLeadDays(),
                        item.internalLeadDays(),
                        item.bundleUnit()
                ))
                .toList();
        return new GenerateRecommendationsCommand(rows);
    }

    ProcessRecommendationsResponse toResponse(RecommendationRunResult result) {
        List<RecommendationResponse> recommendations = result.recommendations().stream()
                .map(this::toRecommendationResponse)
                .toList();
        List<RecommendationGroupResponse> groups = toGroups(result.recommendations());
        List<ControlReportItemResponse> controlReport = result.controlReport().stream()
                .map(this::toControlReportResponse)
                .toList();
        return new ProcessRecommendationsResponse(recommendations, groups, controlReport);
    }

    private RecommendationResponse toRecommendationResponse(PurchaseRecommendation recommendation) {
        return new RecommendationResponse(
                recommendation.sku(),
                recommendation.description(),
                recommendation.family(),
                recommendation.mainProvider(),
                recommendation.finalSuggestedQuantity(),
                recommendation.status().name(),
                recommendation.reason(),
                toSupportResponse(recommendation.support())
        );
    }

    private CalculationSupportResponse toSupportResponse(CalculationSupport support) {
        return new CalculationSupportResponse(
                support.dailyDemand(),
                support.totalLeadDays(),
                support.expectedConsumption(),
                support.totalRequiredStock(),
                support.baseSuggestedQuantity(),
                support.lowerMultiple(),
                support.upperMultiple(),
                support.selectedMultiple(),
                support.differencePercent(),
                support.adjustmentType().name()
        );
    }

    private List<RecommendationGroupResponse> toGroups(List<PurchaseRecommendation> recommendations) {
        Map<GroupKey, List<PurchaseRecommendation>> grouped = new LinkedHashMap<>();
        recommendations.stream()
                .sorted(Comparator.comparing(PurchaseRecommendation::mainProvider).thenComparing(PurchaseRecommendation::family))
                .forEach(recommendation -> grouped
                        .computeIfAbsent(new GroupKey(recommendation.mainProvider(), recommendation.family()), ignored -> new ArrayList<>())
                        .add(recommendation));

        return grouped.entrySet().stream()
                .map(entry -> toGroupResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private RecommendationGroupResponse toGroupResponse(GroupKey key, List<PurchaseRecommendation> items) {
        BigDecimal total = items.stream()
                .map(PurchaseRecommendation::finalSuggestedQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int normalCount = (int) items.stream().filter(item -> item.status() == RecommendationStatus.NORMAL).count();
        int warningCount = (int) items.stream().filter(item -> item.status() == RecommendationStatus.WARNING).count();
        List<GroupItemResponse> groupItems = items.stream()
                .map(item -> new GroupItemResponse(item.sku(), item.description(), item.finalSuggestedQuantity(), item.status().name()))
                .toList();
        return new RecommendationGroupResponse(key.provider(), key.family(), total, normalCount, warningCount, groupItems);
    }

    private ControlReportItemResponse toControlReportResponse(ControlReportItem item) {
        return new ControlReportItemResponse(
                item.sku(),
                item.field(),
                item.reason().name(),
                item.receivedValue(),
                item.suggestedAction()
        );
    }

    private record GroupKey(String provider, String family) {
    }
}
