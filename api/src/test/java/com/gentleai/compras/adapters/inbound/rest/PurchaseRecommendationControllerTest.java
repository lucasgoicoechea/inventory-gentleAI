package com.gentleai.compras.adapters.inbound.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PurchaseRecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void processesDatasetIntoRecommendationsGroupsAndControlReportInMemory() throws Exception {
        String request = """
                {
                  "items": [
                    {
                      "sku": "SKU-OK",
                      "description": "Recommended item",
                      "family": "Family A",
                      "mainProvider": "Provider A",
                      "currentStock": 60,
                      "targetStock": 100,
                      "estimatedMonthlyDemand": 300,
                      "providerLeadDays": 5,
                      "internalLeadDays": 2,
                      "bundleUnit": 12
                    },
                    {
                      "sku": "SKU-MISSING",
                      "description": "Missing internal lead days",
                      "family": "Family A",
                      "mainProvider": "Provider A",
                      "currentStock": 60,
                      "targetStock": 100,
                      "estimatedMonthlyDemand": 300,
                      "providerLeadDays": 5,
                      "bundleUnit": 12
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/recommendations/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recommendations.length()").value(1))
                .andExpect(jsonPath("$.recommendations[0].sku").value("SKU-OK"))
                .andExpect(jsonPath("$.recommendations[0].finalSuggestedQuantity").value(108))
                .andExpect(jsonPath("$.recommendations[0].status").value("NORMAL"))
                .andExpect(jsonPath("$.recommendations[0].support.baseSuggestedQuantity").value(110))
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].provider").value("Provider A"))
                .andExpect(jsonPath("$.groups[0].family").value("Family A"))
                .andExpect(jsonPath("$.groups[0].totalFinalQuantity").value(108))
                .andExpect(jsonPath("$.groups[0].normalCount").value(1))
                .andExpect(jsonPath("$.groups[0].warningCount").value(0))
                .andExpect(jsonPath("$.controlReport.length()").value(1))
                .andExpect(jsonPath("$.controlReport[0].sku").value("SKU-MISSING"))
                .andExpect(jsonPath("$.controlReport[0].field").value("internalLeadDays"))
                .andExpect(jsonPath("$.controlReport[0].reason").value("REQUIRED_FIELD_MISSING"));
    }

    @Test
    void returnsControlReportOnlyWhenNoSkuIsRecommended() throws Exception {
        String request = """
                {
                  "items": [
                    {
                      "sku": "SKU-NO-NEED",
                      "description": "No purchase needed",
                      "family": "Family B",
                      "mainProvider": "Provider B",
                      "currentStock": 200,
                      "targetStock": 100,
                      "estimatedMonthlyDemand": 300,
                      "providerLeadDays": 5,
                      "internalLeadDays": 2,
                      "bundleUnit": 12
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/recommendations/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recommendations.length()").value(0))
                .andExpect(jsonPath("$.groups.length()").value(0))
                .andExpect(jsonPath("$.controlReport.length()").value(1))
                .andExpect(jsonPath("$.controlReport[0].reason").value("NO_PURCHASE_NEEDED"));
    }
}
