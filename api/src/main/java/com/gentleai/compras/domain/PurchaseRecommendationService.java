package com.gentleai.compras.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class PurchaseRecommendationService {

    private static final BigDecimal THIRTY = new BigDecimal("30");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final BigDecimal NORMAL_THRESHOLD = new BigDecimal("20");
    private static final BigDecimal MAXIMUM_TOLERANCE = new BigDecimal("35");

    public RecommendationOutcome recommend(SkuInput input) {
        ValidationIssue validationIssue = validate(input);
        if (validationIssue != null) {
            return RecommendationOutcome.notRecommended(input, validationIssue.reason(), validationIssue.field(), validationIssue.value(), validationIssue.action());
        }

        BigDecimal dailyDemand = input.estimatedMonthlyDemand().divide(THIRTY, 6, RoundingMode.HALF_UP);
        int totalLeadDays = input.providerLeadDays() + input.internalLeadDays();
        BigDecimal expectedConsumption = dailyDemand.multiply(BigDecimal.valueOf(totalLeadDays));
        BigDecimal totalRequiredStock = input.targetStock().add(expectedConsumption);
        BigDecimal baseSuggestedQuantity = totalRequiredStock.subtract(input.currentStock()).max(BigDecimal.ZERO);

        if (isZero(baseSuggestedQuantity)) {
            return RecommendationOutcome.notRecommended(input, NonRecommendationReason.NO_PURCHASE_NEEDED, null, null, "No purchase is needed because current stock covers required stock.");
        }

        BigDecimal bundleUnit = BigDecimal.valueOf(input.bundleUnit());
        BigDecimal[] division = baseSuggestedQuantity.divideAndRemainder(bundleUnit);
        BigDecimal lowerMultiple = division[0].multiply(bundleUnit);
        BigDecimal upperMultiple = division[1].compareTo(BigDecimal.ZERO) == 0
                ? lowerMultiple
                : division[0].add(BigDecimal.ONE).multiply(bundleUnit);

        BigDecimal lowerDifference = differencePercent(baseSuggestedQuantity, lowerMultiple);
        BigDecimal upperDifference = differencePercent(baseSuggestedQuantity, upperMultiple);
        BigDecimal selectedMultiple;
        BigDecimal selectedDifference;

        if (lowerDifference.compareTo(upperDifference) <= 0) {
            selectedMultiple = lowerMultiple;
            selectedDifference = lowerDifference;
        } else {
            selectedMultiple = upperMultiple;
            selectedDifference = upperDifference;
        }

        if (isZero(selectedMultiple)) {
            return RecommendationOutcome.notRecommended(input, NonRecommendationReason.SELECTED_MULTIPLE_ZERO, "bundleUnit", input.bundleUnit(), "Review bundle unit or demand inputs.");
        }

        if (selectedDifference.compareTo(MAXIMUM_TOLERANCE) > 0) {
            return RecommendationOutcome.notRecommended(input, NonRecommendationReason.ADJUSTMENT_ABOVE_TOLERANCE, "bundleUnit", input.bundleUnit(), "Review bundle unit because nearest multiple exceeds tolerance.");
        }

        AdjustmentType adjustmentType = adjustmentType(baseSuggestedQuantity, selectedMultiple);
        RecommendationStatus status = selectedDifference.compareTo(NORMAL_THRESHOLD) <= 0
                ? RecommendationStatus.NORMAL
                : RecommendationStatus.WARNING;

        CalculationSupport support = new CalculationSupport(
                normalize(dailyDemand),
                totalLeadDays,
                normalize(expectedConsumption),
                normalize(totalRequiredStock),
                normalize(baseSuggestedQuantity),
                normalize(lowerMultiple),
                normalize(upperMultiple),
                normalize(selectedMultiple),
                selectedDifference.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros(),
                adjustmentType
        );

        return RecommendationOutcome.recommended(new PurchaseRecommendation(
                input.sku(),
                input.description(),
                input.family(),
                input.mainProvider(),
                normalize(selectedMultiple),
                status,
                "Recommended purchase quantity calculated from stock, demand, lead days, and bundle unit.",
                support
        ));
    }

    private ValidationIssue validate(SkuInput input) {
        if (input == null) {
            return new ValidationIssue("sku", NonRecommendationReason.REQUIRED_FIELD_MISSING, null, "Provide a SKU row.");
        }
        for (RequiredText field : List.of(
                new RequiredText("sku", input.sku()),
                new RequiredText("description", input.description()),
                new RequiredText("family", input.family()),
                new RequiredText("mainProvider", input.mainProvider())
        )) {
            if (field.value() == null || field.value().isBlank()) {
                return new ValidationIssue(field.name(), NonRecommendationReason.REQUIRED_FIELD_MISSING, field.value(), "Provide required text field.");
            }
        }
        for (RequiredNumber field : List.of(
                new RequiredNumber("currentStock", input.currentStock()),
                new RequiredNumber("targetStock", input.targetStock()),
                new RequiredNumber("estimatedMonthlyDemand", input.estimatedMonthlyDemand())
        )) {
            if (field.value() == null) {
                return new ValidationIssue(field.name(), NonRecommendationReason.REQUIRED_FIELD_MISSING, null, "Provide required numeric field.");
            }
            if (field.value().compareTo(BigDecimal.ZERO) < 0) {
                return new ValidationIssue(field.name(), NonRecommendationReason.REQUIRED_FIELD_INVALID, field.value(), "Use a non-negative value.");
            }
        }
        if (input.providerLeadDays() == null) {
            return new ValidationIssue("providerLeadDays", NonRecommendationReason.REQUIRED_FIELD_MISSING, null, "Provide provider lead days.");
        }
        if (input.internalLeadDays() == null) {
            return new ValidationIssue("internalLeadDays", NonRecommendationReason.REQUIRED_FIELD_MISSING, null, "Provide internal lead days.");
        }
        if (input.providerLeadDays() < 0) {
            return new ValidationIssue("providerLeadDays", NonRecommendationReason.REQUIRED_FIELD_INVALID, input.providerLeadDays(), "Use a non-negative value.");
        }
        if (input.internalLeadDays() < 0) {
            return new ValidationIssue("internalLeadDays", NonRecommendationReason.REQUIRED_FIELD_INVALID, input.internalLeadDays(), "Use a non-negative value.");
        }
        if (input.bundleUnit() == null) {
            return new ValidationIssue("bundleUnit", NonRecommendationReason.BUNDLE_UNIT_MISSING, null, "Provide explicit bundle unit.");
        }
        if (input.bundleUnit() <= 0) {
            return new ValidationIssue("bundleUnit", NonRecommendationReason.BUNDLE_UNIT_INVALID, input.bundleUnit(), "Use a bundle unit greater than zero.");
        }
        return null;
    }

    private BigDecimal differencePercent(BigDecimal base, BigDecimal multiple) {
        return base.subtract(multiple).abs().divide(base, 6, RoundingMode.HALF_UP).multiply(ONE_HUNDRED);
    }

    private AdjustmentType adjustmentType(BigDecimal base, BigDecimal selected) {
        int comparison = selected.compareTo(base);
        if (comparison == 0) {
            return AdjustmentType.NONE;
        }
        return comparison < 0 ? AdjustmentType.DOWN : AdjustmentType.UP;
    }

    private boolean isZero(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

    private BigDecimal normalize(BigDecimal value) {
        return value.stripTrailingZeros();
    }

    private record RequiredText(String name, String value) {
    }

    private record RequiredNumber(String name, BigDecimal value) {
    }

    private record ValidationIssue(String field, NonRecommendationReason reason, Object value, String action) {
    }
}
