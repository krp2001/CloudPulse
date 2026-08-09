import type { MonitoredService } from '../types'
import { STATUS_STYLES } from './StatusBadge'

const STATUS_ORDER = ['HEALTHY', 'DEGRADED', 'DOWN', 'RECOVERED', 'UNKNOWN']

export function SummaryCards({ services }: { services: MonitoredService[] }) {
  const counts = STATUS_ORDER.reduce<Record<string, number>>((acc, status) => {
    acc[status] = 0
    return acc
  }, {})

  for (const service of services) {
    const key = service.currentStatus.toUpperCase()
    counts[key in STATUS_STYLES ? key : 'UNKNOWN'] += 1
  }

  return (
    <div role="list" aria-label="Service status summary" className="grid grid-cols-2 gap-3 sm:grid-cols-5">
      {STATUS_ORDER.map((status) => {
        const { label, accentClassName, dotClassName, leftBorderClassName } = STATUS_STYLES[status]
        return (
          <div
            key={status}
            role="listitem"
            aria-label={`${label}: ${counts[status]}`}
            className={`rounded-lg border border-l-4 px-4 py-3 ${accentClassName} ${leftBorderClassName}`}
          >
            <div className="text-3xl font-bold tabular-nums">{counts[status]}</div>
            <div className="mt-1 flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide">
              <span className={`h-1.5 w-1.5 rounded-full ${dotClassName}`} aria-hidden="true" />
              {label}
            </div>
          </div>
        )
      })}
    </div>
  )
}
