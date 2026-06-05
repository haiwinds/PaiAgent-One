import client from './client';
import type { ApiResult, WorkflowDTO } from '../types/workflow';

export async function getWorkflows(): Promise<WorkflowDTO[]> {
  const resp = await client.get<ApiResult<WorkflowDTO[]>>('/workflows');
  return resp.data.data;
}

export async function getWorkflow(id: number): Promise<WorkflowDTO> {
  const resp = await client.get<ApiResult<WorkflowDTO>>(`/workflows/${id}`);
  return resp.data.data;
}

export async function createWorkflow(data: {
  name: string;
  description?: string;
  definition: string;
}): Promise<WorkflowDTO> {
  const resp = await client.post<ApiResult<WorkflowDTO>>('/workflows', data);
  return resp.data.data;
}

export async function updateWorkflow(
  id: number,
  data: { name: string; description?: string; definition: string },
): Promise<WorkflowDTO> {
  const resp = await client.put<ApiResult<WorkflowDTO>>(`/workflows/${id}`, data);
  return resp.data.data;
}

export async function deleteWorkflow(id: number): Promise<void> {
  await client.delete(`/workflows/${id}`);
}
