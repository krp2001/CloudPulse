// Mirrors backend/src/main/java/com/cloudpulse/model enums exactly.
export type MonitorType = 'HTTP' | 'MOCK'

export type ServiceStatus = 'UNKNOWN' | 'HEALTHY' | 'DEGRADED' | 'DOWN' | 'RECOVERED'

export type EvaluationPolicy = 'NORMAL' | 'STRICT'

export type AlertStatus = 'OPEN' | 'ACKNOWLEDGED' | 'RESOLVED'

export type Severity = 'INFO' | 'WARNING' | 'CRITICAL'

// Mirrors backend/src/main/java/com/cloudpulse/model/MonitoredService.java field-for-field
// (the entity is serialized directly by ServiceController, no DTO).
export interface MonitoredService {
  id: string
  name: string
  healthUrl: string
  monitorType: MonitorType
  currentStatus: ServiceStatus
  enabled: boolean
  checkIntervalSeconds: number
  activeEvaluationStrategy: EvaluationPolicy
  createdAt: string
  lastCheckedAt: string | null
}

// Mirrors backend/src/main/java/com/cloudpulse/controller/RegisterServiceRequest.java
export interface RegisterServiceRequest {
  name: string
  healthUrl: string
  monitorType: MonitorType
}

// Mirrors backend/src/main/java/com/cloudpulse/controller/AlertResponse.java
export interface AlertResponse {
  id: string
  serviceId: string | null
  serviceName: string | null
  severity: Severity
  status: AlertStatus
  message: string
  createdAt: string
  acknowledgedAt: string | null
  acknowledgedBy: string | null
  resolvedAt: string | null
}

// Mirrors backend/src/main/java/com/cloudpulse/controller/StatusEventResponse.java
export interface StatusEventResponse {
  id: string
  serviceId: string | null
  serviceName: string | null
  previousStatus: ServiceStatus
  newStatus: ServiceStatus
  reason: string
  occurredAt: string
}
