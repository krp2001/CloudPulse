import { useEffect, useState } from 'react'
import { getServices } from '../api/services'
import type { MonitoredService } from '../types'
import { StatusBadge } from './StatusBadge'
import { SummaryCards } from './SummaryCards'

export function ServiceList() {
  const [services, setServices] = useState<MonitoredService[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false

    getServices()
      .then((data) => {
        if (!cancelled) setServices(data)
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(err instanceof Error ? err.message : 'Failed to load services')
      })

    return () => {
      cancelled = true
    }
  }, [])

  if (error) {
    return (
      <div className="py-4 text-red-700">
        Could not load services: {error}
      </div>
    )
  }

  if (services === null) {
    return <div className="py-4 text-gray-500">Loading services…</div>
  }

  if (services.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center gap-3 py-12 text-center">
        <svg
          className="h-10 w-10 text-gray-300"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
          strokeWidth={1.5}
          aria-hidden="true"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            d="M20.25 6.75H3.75m16.5 0v10.5A2.25 2.25 0 0117.25 19.5H6.75A2.25 2.25 0 014.5 17.25V6.75m15.75 0l-1.5-2.25a1.5 1.5 0 00-1.25-.75H6.5a1.5 1.5 0 00-1.25.75L3.75 6.75M9 12h6"
          />
        </svg>
        <p className="text-sm font-medium text-gray-500">No services registered yet.</p>
      </div>
    )
  }

  const attentionCount = services.filter((service) => {
    const status = service.currentStatus.toUpperCase()
    return status === 'DOWN' || status === 'DEGRADED'
  }).length
  const hasDown = services.some((service) => service.currentStatus.toUpperCase() === 'DOWN')

  const systemStatus = attentionCount === 0
    ? { message: 'All systems operational', dotClassName: 'bg-green-500', textClassName: 'text-green-700' }
    : {
        message: `${attentionCount} service${attentionCount === 1 ? '' : 's'} ${attentionCount === 1 ? 'needs' : 'need'} attention`,
        dotClassName: hasDown ? 'bg-red-500' : 'bg-amber-500',
        textClassName: hasDown ? 'text-red-700' : 'text-amber-700',
      }

  return (
    <div className="space-y-6">
      <div className={`flex items-center gap-2 text-sm font-medium ${systemStatus.textClassName}`}>
        <span className={`h-2 w-2 rounded-full ${systemStatus.dotClassName}`} aria-hidden="true" />
        {systemStatus.message}
      </div>

      <SummaryCards services={services} />

      <div className="overflow-hidden rounded-lg border border-gray-200">
        <table className="w-full border-collapse">
          <thead>
            <tr className="bg-gray-50">
              <th className="px-4 py-2.5 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                Name
              </th>
              <th className="px-4 py-2.5 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                Status
              </th>
              <th className="px-4 py-2.5 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                Health URL
              </th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {services.map((service) => (
              <tr key={service.id} className="hover:bg-gray-50">
                <td className="px-4 py-3 text-gray-900">{service.name}</td>
                <td className="px-4 py-3">
                  <StatusBadge status={service.currentStatus} />
                </td>
                <td className="px-4 py-3">
                  <a
                    href={service.healthUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="font-mono text-sm text-gray-500 hover:text-blue-600 hover:underline"
                  >
                    {service.healthUrl}
                  </a>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
