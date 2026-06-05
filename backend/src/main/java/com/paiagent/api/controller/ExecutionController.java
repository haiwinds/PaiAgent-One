package com.paiagent.api.controller;

import com.paiagent.api.ApiResult;
import com.paiagent.api.dto.request.ExecuteWorkflowRequest;
import com.paiagent.api.dto.response.ExecutionResponse;
import com.paiagent.persistence.entity.ExecutionRecord;
import com.paiagent.service.ExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExecutionController {

    private final ExecutionService executionService;

    @PostMapping("/workflows/{workflowId}/execute")
    public ApiResult<ExecutionResponse> execute(@PathVariable Long workflowId,
                                                @Valid @RequestBody ExecuteWorkflowRequest request) {
        ExecutionRecord record = executionService.submitExecution(workflowId, request.getUserInput());
        return ApiResult.ok(ExecutionResponse.from(record));
    }

    @GetMapping("/executions/{id}")
    public ApiResult<ExecutionResponse> getById(@PathVariable Long id) {
        ExecutionRecord record = executionService.getById(id);
        return ApiResult.ok(ExecutionResponse.from(record));
    }

    @GetMapping("/workflows/{workflowId}/executions")
    public ApiResult<List<ExecutionResponse>> getHistory(@PathVariable Long workflowId) {
        List<ExecutionResponse> list = executionService.getByWorkflowId(workflowId).stream()
                .map(ExecutionResponse::from)
                .toList();
        return ApiResult.ok(list);
    }
}
