package com.paiagent.api.controller;

import com.paiagent.api.ApiResult;
import com.paiagent.api.dto.request.CreateWorkflowRequest;
import com.paiagent.api.dto.request.UpdateWorkflowRequest;
import com.paiagent.api.dto.response.WorkflowResponse;
import com.paiagent.persistence.entity.WorkflowConfig;
import com.paiagent.service.WorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;

    @PostMapping
    public ApiResult<WorkflowResponse> create(@Valid @RequestBody CreateWorkflowRequest request) {
        WorkflowConfig config = workflowService.create(
                request.getName(), request.getDescription(), request.getDefinition());
        return ApiResult.ok(WorkflowResponse.from(config));
    }

    @GetMapping
    public ApiResult<List<WorkflowResponse>> list() {
        List<WorkflowResponse> list = workflowService.listAll().stream()
                .map(WorkflowResponse::from)
                .toList();
        return ApiResult.ok(list);
    }

    @GetMapping("/{id}")
    public ApiResult<WorkflowResponse> getById(@PathVariable Long id) {
        WorkflowConfig config = workflowService.getById(id);
        return ApiResult.ok(WorkflowResponse.from(config));
    }

    @PutMapping("/{id}")
    public ApiResult<WorkflowResponse> update(@PathVariable Long id,
                                              @Valid @RequestBody UpdateWorkflowRequest request) {
        WorkflowConfig config = workflowService.update(
                id, request.getName(), request.getDescription(), request.getDefinition());
        return ApiResult.ok(WorkflowResponse.from(config));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        workflowService.delete(id);
        return ApiResult.ok();
    }
}
