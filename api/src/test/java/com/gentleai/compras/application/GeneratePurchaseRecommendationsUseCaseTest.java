package com.gentleai.compras.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.gentleai.compras.domain.SkuInput;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeneratePurchaseRecommendationsUseCaseTest {

    @Test
    void processesRowsIntoRecommendationsAndControlReport() {
        GeneratePurchaseRecommendationsUseCase useCase = new GeneratePurchaseRecommendationsUseCase();
        SkuInput recommended = new SkuInput("SKU-OK", "Ok", "Family A", "Provider A", new BigDecimal("60"), new BigDecimal("100"), new BigDecimal("300"), 5, 2, 12);
        SkuInput rejected = new SkuInput("SKU-BAD", "Bad", "Family A", "Provider A", new BigDecimal("60"), new BigDecimal("100"), new BigDecimal("300"), 5, null, 12);

        RecommendationRunResult result = useCase.generate(new GenerateRecommendationsCommand(List.of(recommended, rejected)));

        assertThat(result.recommendations()).hasSize(1);
        assertThat(result.controlReport()).hasSize(1);
        assertThat(result.recommendations().get(0).sku()).isEqualTo("SKU-OK");
        assertThat(result.controlReport().get(0).sku()).isEqualTo("SKU-BAD");
    }
}
