package com.paiagent.api.dto.response;

import com.paiagent.persistence.entity.ModelConfig;
import lombok.Data;

@Data
public class ModelInfoResponse {
    private Long id;
    private String provider;
    private String modelName;
    private String displayName;
    private Boolean isActive;

    public static ModelInfoResponse from(ModelConfig config) {
        ModelInfoResponse resp = new ModelInfoResponse();
        resp.setId(config.getId());
        resp.setProvider(config.getProvider());
        resp.setModelName(config.getModelName());
        resp.setDisplayName(config.getDisplayName());
        resp.setIsActive(config.getIsActive());
        return resp;
    }
}
