import { get } from './client'
import type { HealthCheckResultResponse } from '../types'

// GET /api/services/{id}/health-checks -> HealthCheckHistoryController.listForService
export function getHealthChecks(serviceId: string): Promise<HealthCheckResultResponse[]> {
  return get<HealthCheckResultResponse[]>(`/services/${serviceId}/health-checks`)
}
