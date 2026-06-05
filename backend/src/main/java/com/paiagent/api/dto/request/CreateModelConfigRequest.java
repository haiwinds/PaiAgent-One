package com.paiagent.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateModelConfigRequest {
    @NotBlank(message = "Provider is required")
    private String provider;
    @NotBlank(message = "Model name is required")
    private String modelName;
    private String displayName;
    @NotBlank(message = "API key is required")
    private String apiKey;
    private String baseUrl;
}
