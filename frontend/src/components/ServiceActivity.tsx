import { useEffect, useState } from 'react'
import { getServices } from '../api/services'
import type { MonitoredService } from '../types'
import { ServiceControls } from './ServiceControls'
import { StatusTimeline } from './StatusTimeline'

// Pick a service to see its manual controls (run check / enable / disable) and its
// status-event timeline. Kept self-contained so it doesn't touch the services table.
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
    return <div className="py-4 text-red-700">Could not load services: {error}</div>
  }

  if (services === null) {
    return <div className="py-4 text-gray-500">Loading…</div>
  }

  if (services.length === 0) {
    return (
      <div className="py-4 text-sm text-gray-500">
        Register a service to see its controls and history.
      </div>
    )
  }

  const selected = services.find((service) => service.id === selectedId) ?? services[0]

  return (
    <div className="space-y-4">
      <label className="flex items-center gap-2 text-sm">
        <span className="font-medium text-gray-700">Service</span>
        <select
          value={selected.id}
          onChange={(event) => setSelectedId(event.target.value)}
          className="rounded-md border border-gray-300 px-2 py-1 text-sm text-gray-800"
        >
          {services.map((service) => (
            <option key={service.id} value={service.id}>
              {service.name}
            </option>
          ))}
        </select>
      </label>

      <ServiceControls service={selected} onChanged={handleChanged} />

      <div>
        <h3 className="mb-2 text-sm font-semibold text-gray-700">Event timeline</h3>
        <StatusTimeline serviceId={selected.id} reloadKey={reloadKey} />
      </div>
    </div>
  )
}
