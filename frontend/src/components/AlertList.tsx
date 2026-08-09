import { useEffect, useState } from 'react'
import { acknowledgeAlert, getAlerts, resolveAlert } from '../api/alerts'
import type { AlertResponse, Severity } from '../types'

// Colour per alert severity (mirrors the backend Severity enum).
const SEVERITY_STYLE: Record<Severity, { label: string; badge: string; leftBorder: string }> = {
  CRITICAL: { label: 'Critical', badge: 'bg-red-100 text-red-800', leftBorder: 'border-l-red-500' },
  WARNING: { label: 'Warning', badge: 'bg-amber-100 text-amber-800', leftBorder: 'border-l-amber-500' },
  INFO: { label: 'Info', badge: 'bg-gray-100 text-gray-700', leftBorder: 'border-l-gray-400' },
}

// Readable local time; falls back to the raw string if it can't be parsed.
function formatTime(value: string | null): string {
  if (!value) return ''
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString()
}

export function AlertList() {
  const [alerts, setAlerts] = useState<AlertResponse[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [actionError, setActionError] = useState<string | null>(null)
  const [busyId, setBusyId] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false

    getAlerts()
      .then((data) => {
        if (!cancelled) setAlerts(data)
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(err instanceof Error ? err.message : 'Failed to load alerts')
      })

    return () => {
      cancelled = true
    }
  }, [])

  // Re-fetch after acknowledging or resolving, reusing the initial-load endpoint.
  function reload() {
    return getAlerts()
      .then((data) => {
        setAlerts(data)
        setError(null)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Failed to load alerts')
      })
  }

  async function runAction(action: () => Promise<unknown>, id: string) {
    setActionError(null)
    setBusyId(id)
    try {
      await action()
      await reload()
    } catch (err: unknown) {
      setActionError(err instanceof Error ? err.message : 'The action could not be completed')
    } finally {
      setBusyId(null)
    }
  }

  if (error) {
    return <div role="alert" className="py-4 text-red-700">Could not load alerts: {error}</div>
  }

  if (alerts === null) {
    return <div role="status" aria-live="polite" className="py-4 text-gray-500">Loading alerts…</div>
  }

  // "Active" means anything the operator hasn't resolved yet.
  const active = alerts.filter((alert) => alert.status !== 'RESOLVED')

  if (active.length === 0) {
    return (
      <div role="status" className="flex flex-col items-center justify-center gap-2 py-10 text-center">
        <span className="h-2.5 w-2.5 rounded-full bg-green-500" aria-hidden="true" />
        <p className="text-sm font-medium text-gray-500">No active alerts.</p>
      </div>
    )
  }

  return (
    <div className="space-y-3">
      {actionError && (
        <div role="alert" className="rounded-md border border-red-200 bg-red-50 px-4 py-2 text-sm text-red-700">
          {actionError}
        </div>
      )}

      {active.map((alert) => {
        const severity = SEVERITY_STYLE[alert.severity]
        const busy = busyId === alert.id
        return (
          <article
            key={alert.id}
            aria-label={`${severity.label} alert for ${alert.serviceName ?? 'unknown service'}`}
            aria-busy={busy}
            className={`flex flex-col gap-4 rounded-md border border-l-4 border-gray-200 bg-white px-4 py-3 sm:flex-row sm:items-start sm:justify-between ${severity.leftBorder}`}
          >
            <div className="min-w-0">
              <div className="flex items-center gap-2">
                <span className={`inline-flex rounded-full px-2 py-0.5 text-xs font-semibold ${severity.badge}`}>
                  {severity.label}
                </span>
                {alert.status === 'ACKNOWLEDGED' && (
                  <span className="text-xs font-medium text-gray-500">
                    acknowledged{alert.acknowledgedBy ? ` by ${alert.acknowledgedBy}` : ''}
                  </span>
                )}
              </div>
              <p className="mt-1 text-sm text-gray-900">{alert.message}</p>
              <p className="mt-0.5 text-xs text-gray-600">
                {alert.serviceName ?? 'Unknown service'} ·{' '}
                <time dateTime={alert.createdAt}>{formatTime(alert.createdAt)}</time>
              </p>
            </div>

            <div className="flex shrink-0 flex-wrap gap-2">
              {alert.status === 'OPEN' && (
                <button
                  type="button"
                  disabled={busy}
                  aria-label={`Acknowledge alert for ${alert.serviceName ?? 'unknown service'}`}
                  onClick={() => runAction(() => acknowledgeAlert(alert.id, 'operator'), alert.id)}
                  className="rounded-md border border-gray-300 px-2.5 py-1 text-xs font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50"
                >
                  Acknowledge
                </button>
              )}
              <button
                type="button"
                disabled={busy}
                aria-label={`Resolve alert for ${alert.serviceName ?? 'unknown service'}`}
                onClick={() => runAction(() => resolveAlert(alert.id), alert.id)}
                className="rounded-md border border-green-200 px-2.5 py-1 text-xs font-medium text-green-700 hover:bg-green-50 disabled:opacity-50"
              >
                Resolve
              </button>
            </div>
          </article>
        )
      })}
    </div>
  )
}
