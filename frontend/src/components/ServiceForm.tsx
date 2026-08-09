import { useId, useState } from 'react'
import { useDialogFocus } from '../hooks/useDialogFocus'
import type { MonitorType, RegisterServiceRequest } from '../types'

interface ServiceFormProps {
  title: string
  submitLabel: string
  initial?: RegisterServiceRequest
  onSubmit: (request: RegisterServiceRequest) => Promise<void>
  onClose: () => void
}

const MONITOR_TYPES: MonitorType[] = ['HTTP', 'MOCK']

const inputClassName =
  'w-full rounded-md border border-gray-300 px-3 py-1.5 text-sm text-gray-900 focus:border-blue-500'
const labelClassName = 'mb-1 block text-sm font-medium text-gray-700'

export function ServiceForm({ title, submitLabel, initial, onSubmit, onClose }: ServiceFormProps) {
  const titleId = useId()
  const errorId = useId()
  const dialogRef = useDialogFocus(onClose)
  const [name, setName] = useState(initial?.name ?? '')
  const [healthUrl, setHealthUrl] = useState(initial?.healthUrl ?? '')
  const [monitorType, setMonitorType] = useState<MonitorType>(initial?.monitorType ?? 'HTTP')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      await onSubmit({ name, healthUrl, monitorType })
      // On success the parent closes this form; nothing more to do here.
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Something went wrong')
      setSubmitting(false)
    }
  }

  return (
    <div className="fixed inset-0 z-20 flex items-center justify-center bg-black/30 p-4">
      <div
        ref={dialogRef}
        role="dialog"
        aria-modal="true"
        aria-labelledby={titleId}
        aria-describedby={error ? errorId : undefined}
        aria-busy={submitting}
        tabIndex={-1}
        className="w-full max-w-md rounded-lg border border-gray-200 bg-white p-6 shadow-lg"
      >
        <h3 id={titleId} className="mb-4 text-lg font-semibold text-gray-900">{title}</h3>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="service-name" className={labelClassName}>Name</label>
            <input
              id="service-name"
              type="text"
              autoComplete="off"
              data-autofocus
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              className={inputClassName}
            />
          </div>

          <div>
            <label htmlFor="service-health-url" className={labelClassName}>Health URL</label>
            <input
              id="service-health-url"
              type="url"
              autoComplete="url"
              value={healthUrl}
              onChange={(e) => setHealthUrl(e.target.value)}
              required
              placeholder="http://localhost:8081/health"
              className={inputClassName}
            />
          </div>

          <div>
            <label htmlFor="service-monitor-type" className={labelClassName}>Monitor type</label>
            <select
              id="service-monitor-type"
              value={monitorType}
              onChange={(e) => setMonitorType(e.target.value as MonitorType)}
              className={inputClassName}
            >
              {MONITOR_TYPES.map((type) => (
                <option key={type} value={type}>{type}</option>
              ))}
            </select>
          </div>

          {error && <p id={errorId} role="alert" className="text-sm text-red-700">{error}</p>}

          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="rounded-md border border-gray-300 px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={submitting}
              className="rounded-md bg-blue-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
            >
              {submitting ? 'Saving…' : submitLabel}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
