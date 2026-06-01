package com.gentleai.compras;

import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

class ArchitectureBoundaryTest {

    @Test
    void phaseOneDefinesHexagonalPackageBoundaries() {
        for (String packageName : new String[] {
                "com.gentleai.compras.domain.package-info",
                "com.gentleai.compras.application.package-info",
                "com.gentleai.compras.infrastructure.package-info",
                "com.gentleai.compras.adapters.package-info",
                "com.gentleai.compras.config.package-info"
        }) {
            assertThatCode(() -> Class.forName(packageName)).doesNotThrowAnyException();
        }
    }
}
