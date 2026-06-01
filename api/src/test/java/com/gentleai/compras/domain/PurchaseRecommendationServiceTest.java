package com.gentleai.compras.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PurchaseRecommendationServiceTest {

    private final PurchaseRecommendationService service = new PurchaseRecommendationService();

    @Test
    void rejectsSkuWhenRequiredFieldIsMissing() {
        SkuInput input = validSku().withInternalLeadDays(null);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isFalse();
        assertThat(outcome.reason()).isEqualTo(NonRecommendationReason.REQUIRED_FIELD_MISSING);
        assertThat(outcome.controlReportItem()).isNotNull();
        assertThat(outcome.controlReportItem().field()).isEqualTo("internalLeadDays");
    }

    @Test
    void rejectsSkuWhenBundleUnitIsMissingAndDoesNotAssumeOne() {
        SkuInput input = validSku().withBundleUnit(null);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isFalse();
        assertThat(outcome.reason()).isEqualTo(NonRecommendationReason.BUNDLE_UNIT_MISSING);
        assertThat(outcome.controlReportItem().field()).isEqualTo("bundleUnit");
    }

    @Test
    void acceptsExplicitBundleUnitOne() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("70"))
                .withProviderLeadDays(2)
                .withInternalLeadDays(1)
                .withBundleUnit(1);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isTrue();
        assertThat(outcome.recommendation().finalSuggestedQuantity()).isEqualByComparingTo("60");
        assertThat(outcome.recommendation().status()).isEqualTo(RecommendationStatus.NORMAL);
        assertThat(outcome.recommendation().support().adjustmentType()).isEqualTo(AdjustmentType.NONE);
    }

    @Test
    void calculatesNormalRecommendationWithDownwardBundleAdjustment() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("60"))
                .withTargetStock(new BigDecimal("100"))
                .withEstimatedMonthlyDemand(new BigDecimal("300"))
                .withProviderLeadDays(5)
                .withInternalLeadDays(2)
                .withBundleUnit(12);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isTrue();
        assertThat(outcome.recommendation().finalSuggestedQuantity()).isEqualByComparingTo("108");
        assertThat(outcome.recommendation().status()).isEqualTo(RecommendationStatus.NORMAL);
        assertThat(outcome.recommendation().support().dailyDemand()).isEqualByComparingTo("10");
        assertThat(outcome.recommendation().support().totalLeadDays()).isEqualTo(7);
        assertThat(outcome.recommendation().support().expectedConsumption()).isEqualByComparingTo("70");
        assertThat(outcome.recommendation().support().totalRequiredStock()).isEqualByComparingTo("170");
        assertThat(outcome.recommendation().support().baseSuggestedQuantity()).isEqualByComparingTo("110");
        assertThat(outcome.recommendation().support().selectedMultiple()).isEqualByComparingTo("108");
        assertThat(outcome.recommendation().support().adjustmentType()).isEqualTo(AdjustmentType.DOWN);
    }

    @Test
    void calculatesNormalRecommendationWithUpwardBundleAdjustment() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("80"))
                .withTargetStock(new BigDecimal("100"))
                .withEstimatedMonthlyDemand(new BigDecimal("300"))
                .withProviderLeadDays(3)
                .withInternalLeadDays(2)
                .withBundleUnit(12);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isTrue();
        assertThat(outcome.recommendation().finalSuggestedQuantity()).isEqualByComparingTo("72");
        assertThat(outcome.recommendation().status()).isEqualTo(RecommendationStatus.NORMAL);
        assertThat(outcome.recommendation().support().adjustmentType()).isEqualTo(AdjustmentType.UP);
    }

    @Test
    void rejectsSkuWhenThereIsNoPurchaseNeed() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("200"))
                .withTargetStock(new BigDecimal("100"))
                .withEstimatedMonthlyDemand(new BigDecimal("300"))
                .withProviderLeadDays(5)
                .withInternalLeadDays(2);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isFalse();
        assertThat(outcome.reason()).isEqualTo(NonRecommendationReason.NO_PURCHASE_NEEDED);
    }

    @Test
    void classifiesWarningWhenAdjustmentIsBetweenTwentyAndThirtyFivePercent() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("69"))
                .withTargetStock(new BigDecimal("100"))
                .withEstimatedMonthlyDemand(BigDecimal.ZERO)
                .withProviderLeadDays(0)
                .withInternalLeadDays(0)
                .withBundleUnit(24);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isTrue();
        assertThat(outcome.recommendation().finalSuggestedQuantity()).isEqualByComparingTo("24");
        assertThat(outcome.recommendation().status()).isEqualTo(RecommendationStatus.WARNING);
    }

    @Test
    void rejectsSkuWhenAdjustmentExceedsThirtyFivePercent() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("69"))
                .withTargetStock(new BigDecimal("100"))
                .withEstimatedMonthlyDemand(BigDecimal.ZERO)
                .withProviderLeadDays(0)
                .withInternalLeadDays(0)
                .withBundleUnit(50);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isFalse();
        assertThat(outcome.reason()).isEqualTo(NonRecommendationReason.ADJUSTMENT_ABOVE_TOLERANCE);
    }

    @Test
    void rejectsSkuWhenSelectedMultipleWouldBeZero() {
        SkuInput input = validSku()
                .withCurrentStock(new BigDecimal("98"))
                .withTargetStock(new BigDecimal("100"))
                .withEstimatedMonthlyDemand(BigDecimal.ZERO)
                .withProviderLeadDays(0)
                .withInternalLeadDays(0)
                .withBundleUnit(100);

        RecommendationOutcome outcome = service.recommend(input);

        assertThat(outcome.recommended()).isFalse();
        assertThat(outcome.reason()).isEqualTo(NonRecommendationReason.SELECTED_MULTIPLE_ZERO);
    }

    private static SkuInput validSku() {
        return new SkuInput(
                "SKU-001",
                "Sample product",
                "Family A",
                "Provider A",
                new BigDecimal("60"),
                new BigDecimal("100"),
                new BigDecimal("300"),
                5,
                2,
                12
        );
    }
}
