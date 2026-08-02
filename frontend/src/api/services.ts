import { get, post } from './client'
import type { MonitoredService, RegisterServiceRequest } from '../types'

// GET /api/services -> ServiceController.listServices
export function getServices(): Promise<MonitoredService[]> {
  return get<MonitoredService[]>('/services')
}

// GET /api/services/{id} -> ServiceController.getService
export function getService(id: string): Promise<MonitoredService> {
  return get<MonitoredService>(`/services/${id}`)
}

// POST /api/services -> ServiceController.registerService
export function registerService(request: RegisterServiceRequest): Promise<MonitoredService> {
  return post<MonitoredService>('/services', request)
}

// POST /api/services/{id}/check -> ServiceController.runCheck
export function runCheck(id: string): Promise<MonitoredService> {
  return post<MonitoredService>(`/services/${id}/check`)
}

// POST /api/services/{id}/enable -> ServiceController.enable
export function enableService(id: string): Promise<MonitoredService> {
  return post<MonitoredService>(`/services/${id}/enable`)
}

// POST /api/services/{id}/disable -> ServiceController.disable
export function disableService(id: string): Promise<MonitoredService> {
  return post<MonitoredService>(`/services/${id}/disable`)
}
