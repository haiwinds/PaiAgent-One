package com.paiagent.api.controller;

import com.paiagent.api.ApiResult;
import com.paiagent.api.dto.request.CreateModelConfigRequest;
import com.paiagent.api.dto.response.ModelInfoResponse;
import com.paiagent.persistence.entity.ModelConfig;
import com.paiagent.service.ModelConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
public class ModelController {

    private final ModelConfigService modelConfigService;

    @GetMapping
    public ApiResult<List<ModelInfoResponse>> list() {
        List<ModelInfoResponse> list = modelConfigService.listAll().stream()
                .map(ModelInfoResponse::from)
                .toList();
        return ApiResult.ok(list);
    }

    @PostMapping
    public ApiResult<ModelInfoResponse> create(@Valid @RequestBody CreateModelConfigRequest request) {
        ModelConfig config = ModelConfig.builder()
                .provider(request.getProvider())
                .modelName(request.getModelName())
                .displayName(request.getDisplayName())
                .apiKey(request.getApiKey())
                .baseUrl(request.getBaseUrl())
                .build();
        ModelConfig saved = modelConfigService.create(config);
        return ApiResult.ok(ModelInfoResponse.from(saved));
    }

    @PutMapping("/{id}")
    public ApiResult<ModelInfoResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody CreateModelConfigRequest request) {
        ModelConfig config = ModelConfig.builder()
                .provider(request.getProvider())
                .modelName(request.getModelName())
                .displayName(request.getDisplayName())
                .apiKey(request.getApiKey())
                .baseUrl(request.getBaseUrl())
                .isActive(true)
                .build();
        ModelConfig updated = modelConfigService.update(id, config);
        return ApiResult.ok(ModelInfoResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        modelConfigService.delete(id);
        return ApiResult.ok();
    }
}
