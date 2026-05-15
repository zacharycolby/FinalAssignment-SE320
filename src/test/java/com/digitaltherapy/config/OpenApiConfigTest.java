package com.digitaltherapy.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    void openAPI_hasCorrectTitle() {
        OpenAPI api = config.openAPI();
        assertThat(api.getInfo().getTitle()).isEqualTo("Digital Therapy Assistant API");
    }

    @Test
    void openAPI_hasVersion() {
        OpenAPI api = config.openAPI();
        assertThat(api.getInfo().getVersion()).isEqualTo("1.0.0");
    }

    @Test
    void openAPI_hasBearerAuthSecurityScheme() {
        OpenAPI api = config.openAPI();
        assertThat(api.getComponents().getSecuritySchemes()).containsKey("bearerAuth");
        assertThat(api.getComponents().getSecuritySchemes().get("bearerAuth").getScheme()).isEqualTo("bearer");
    }

    @Test
    void openAPI_hasSecurityRequirement() {
        OpenAPI api = config.openAPI();
        assertThat(api.getSecurity()).isNotEmpty();
    }
}
