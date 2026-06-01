package com.gentleai.compras.config;

import com.gentleai.compras.application.GeneratePurchaseRecommendationsUseCase;
import com.gentleai.compras.domain.PurchaseRecommendationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    PurchaseRecommendationService purchaseRecommendationService() {
        return new PurchaseRecommendationService();
    }

    @Bean
    GeneratePurchaseRecommendationsUseCase generatePurchaseRecommendationsUseCase(PurchaseRecommendationService service) {
        return new GeneratePurchaseRecommendationsUseCase(service);
    }
}
