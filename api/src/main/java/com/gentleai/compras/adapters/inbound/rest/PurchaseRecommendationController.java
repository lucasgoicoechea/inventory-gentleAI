package com.gentleai.compras.adapters.inbound.rest;

import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsRequest;
import com.gentleai.compras.adapters.inbound.rest.dto.ProcessRecommendationsResponse;
import com.gentleai.compras.application.GeneratePurchaseRecommendationsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class PurchaseRecommendationController {

    private final GeneratePurchaseRecommendationsUseCase useCase;
    private final PurchaseRecommendationRestMapper mapper;

    public PurchaseRecommendationController(GeneratePurchaseRecommendationsUseCase useCase) {
        this.useCase = useCase;
        this.mapper = new PurchaseRecommendationRestMapper();
    }

    @PostMapping("/process")
    public ResponseEntity<ProcessRecommendationsResponse> process(@RequestBody ProcessRecommendationsRequest request) {
        return ResponseEntity.ok(mapper.toResponse(useCase.generate(mapper.toCommand(request))));
    }
}
