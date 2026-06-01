package com.gentleai.compras.application;

import com.gentleai.compras.domain.SkuInput;
import java.util.List;

public record GenerateRecommendationsCommand(List<SkuInput> rows) {
    public GenerateRecommendationsCommand {
        rows = rows == null ? List.of() : List.copyOf(rows);
    }
}
