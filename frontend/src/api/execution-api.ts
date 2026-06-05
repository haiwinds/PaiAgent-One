import client from './client';
import type { ApiResult, ExecutionDTO, ModelInfoDTO } from '../types/workflow';

export async function executeWorkflow(
  workflowId: number,
  userInput: string,
): Promise<ExecutionDTO> {
  const resp = await client.post<ApiResult<ExecutionDTO>>(
    `/workflows/${workflowId}/execute`,
    { userInput },
  );
  return resp.data.data;
}

export async function getExecution(id: number): Promise<ExecutionDTO> {
  const resp = await client.get<ApiResult<ExecutionDTO>>(`/executions/${id}`);
  return resp.data.data;
}

export async function getExecutionHistory(workflowId: number): Promise<ExecutionDTO[]> {
  const resp = await client.get<ApiResult<ExecutionDTO[]>>(
    `/workflows/${workflowId}/executions`,
  );
  return resp.data.data;
}

export async function getModels(): Promise<ModelInfoDTO[]> {
  const resp = await client.get<ApiResult<ModelInfoDTO[]>>('/models');
  return resp.data.data;
}
