import { useEffect, useState } from 'react'
import { getServices } from '../api/services'
import type { MonitoredService } from '../types'
import { EvaluationPolicyControl } from './EvaluationPolicyControl'
import { HealthCheckTimeline } from './HealthCheckTimeline'
import { ServiceControls } from './ServiceControls'
import { StatusBadge } from './StatusBadge'
import { StatusTimeline } from './StatusTimeline'

// Pick a service to manage its evaluation policy and manual controls, then inspect
// its health-check and status-event timelines without disturbing the services table.
export function ServiceActivity() {
  const [services, setServices] = useState<MonitoredService[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [selectedId, setSelectedId] = useState<string>('')
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false

    getServices()
      .then((data) => {
        if (cancelled) return
        setServices(data)
        setSelectedId(data[0]?.id ?? '')
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(err instanceof Error ? err.message : 'Failed to load services')
      })

    return () => {
      cancelled = true
    }
  }, [])

  // After a manual action, re-fetch the services (status/enabled may have changed) and
  // bump the key so the timeline re-pulls any new event, keeping the current selection.
  async function handleChanged() {
    try {
      const data = await getServices()
      setServices(data)
      setSelectedId((current) =>
        current && data.some((service) => service.id === current) ? current : data[0]?.id ?? '',
      )
      setReloadKey((key) => key + 1)
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to refresh services')
    }
  }

  if (error) {
    return <div role="alert" className="py-4 text-red-700">Could not load services: {error}</div>
  }

  if (services === null) {
    return <div role="status" aria-live="polite" className="py-4 text-gray-500">Loading service details…</div>
  }

  if (services.length === 0) {
    return (
      <div role="status" className="py-4 text-sm text-gray-500">
        Register a service to see its controls and history.
      </div>
    )
  }

  const selected = services.find((service) => service.id === selectedId) ?? services[0]
  const lastChecked = selected.lastCheckedAt
    ? new Date(selected.lastCheckedAt).toLocaleString()
    : 'Not checked yet'

  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-1.5 text-sm sm:flex-row sm:items-center sm:gap-2">
        <label htmlFor="activity-service" className="font-medium text-gray-700">Service</label>
        <select
          id="activity-service"
          value={selected.id}
          onChange={(event) => setSelectedId(event.target.value)}
          className="rounded-md border border-gray-300 px-3 py-2 text-sm text-gray-800"
        >
          {services.map((service) => (
            <option key={service.id} value={service.id}>
              {service.name}
            </option>
          ))}
        </select>
      </div>

      <div className="rounded-md border border-gray-200 bg-white p-4">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div>
            <p className="font-semibold text-gray-900">{selected.name}</p>
            <p className="mt-0.5 break-all font-mono text-xs text-gray-500">{selected.healthUrl}</p>
          </div>
          <StatusBadge status={selected.currentStatus} />
        </div>
        <dl className="mt-3 grid grid-cols-2 gap-3 text-xs sm:grid-cols-3">
          <div>
            <dt className="text-gray-500">Last checked</dt>
            <dd className="font-medium text-gray-800">{lastChecked}</dd>
          </div>
          <div>
            <dt className="text-gray-500">Check interval</dt>
            <dd className="font-medium text-gray-800">{selected.checkIntervalSeconds} seconds</dd>
          </div>
          <div>
            <dt className="text-gray-500">Monitor type</dt>
            <dd className="font-medium text-gray-800">{selected.monitorType}</dd>
          </div>
        </dl>
      </div>

      <EvaluationPolicyControl service={selected} onChanged={handleChanged} />

      <ServiceControls service={selected} onChanged={handleChanged} />

      <div className="grid gap-6 lg:grid-cols-2">
        <div role="region" aria-labelledby="health-timeline-heading">
          <h3 id="health-timeline-heading" className="mb-2 text-sm font-semibold text-gray-700">Health-check history</h3>
          <HealthCheckTimeline serviceId={selected.id} reloadKey={reloadKey} />
        </div>

        <div role="region" aria-labelledby="event-timeline-heading">
          <h3 id="event-timeline-heading" className="mb-2 text-sm font-semibold text-gray-700">Status-event timeline</h3>
          <StatusTimeline serviceId={selected.id} reloadKey={reloadKey} />
        </div>
      </div>
    </div>
  )
}
