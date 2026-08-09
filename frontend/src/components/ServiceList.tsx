import { useEffect, useState } from 'react'
import { deleteService, getServices, registerService, updateService } from '../api/services'
import type { MonitoredService, RegisterServiceRequest } from '../types'
import { ConfirmDialog } from './ConfirmDialog'
import { ServiceForm } from './ServiceForm'
import { StatusBadge } from './StatusBadge'
import { SummaryCards } from './SummaryCards'

type FormState =
  | { mode: 'add' }
  | { mode: 'edit'; service: MonitoredService }

export function ServiceList() {
  const [services, setServices] = useState<MonitoredService[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [formState, setFormState] = useState<FormState | null>(null)
  const [deleting, setDeleting] = useState<MonitoredService | null>(null)
  const [deleteBusy, setDeleteBusy] = useState(false)
  const [actionError, setActionError] = useState<string | null>(null)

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

  // Re-fetch the list after a mutation, reusing the same endpoint as the initial load.
  function reload() {
    return getServices()
      .then((data) => {
        setServices(data)
        setError(null)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Failed to load services')
      })
  }

  async function handleFormSubmit(request: RegisterServiceRequest) {
    if (formState?.mode === 'edit') {
      await updateService(formState.service.id, request)
    } else {
      await registerService(request)
    }
    setFormState(null)
    await reload()
  }

  async function handleConfirmDelete() {
    if (!deleting) return
    setDeleteBusy(true)
    try {
      await deleteService(deleting.id)
      setDeleting(null)
      await reload()
    } catch (err: unknown) {
      setDeleting(null)
      setActionError(err instanceof Error ? err.message : 'Could not delete the service')
    } finally {
      setDeleteBusy(false)
    }
  }

  const modals = (
    <>
      {formState && (
        <ServiceForm
          title={formState.mode === 'edit' ? 'Edit Service' : 'Add Service'}
          submitLabel={formState.mode === 'edit' ? 'Save' : 'Add'}
          initial={
            formState.mode === 'edit'
              ? {
                  name: formState.service.name,
                  healthUrl: formState.service.healthUrl,
                  monitorType: formState.service.monitorType,
                }
              : undefined
          }
          onSubmit={handleFormSubmit}
          onClose={() => setFormState(null)}
        />
      )}
      {deleting && (
        <ConfirmDialog
          title="Delete service"
          message={`Delete "${deleting.name}"? This cannot be undone.`}
          confirmLabel="Delete"
          busy={deleteBusy}
          onConfirm={handleConfirmDelete}
          onCancel={() => setDeleting(null)}
        />
      )}
    </>
  )

  if (error) {
    return (
      <>
        {modals}
        <div role="alert" className="py-4 text-red-700">
          Could not load services: {error}
        </div>
      </>
    )
  }

  if (services === null) {
    return (
      <>
        {modals}
        <div role="status" aria-live="polite" className="py-4 text-gray-500">Loading services…</div>
      </>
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
    <>
      {modals}
      <div className="space-y-6">
        {actionError && (
          <div role="alert" className="rounded-md border border-red-200 bg-red-50 px-4 py-2 text-sm text-red-700">
            {actionError}
          </div>
        )}

        <div className="flex justify-end">
          <button
            type="button"
            onClick={() => {
              setActionError(null)
              setFormState({ mode: 'add' })
            }}
            className="rounded-md bg-blue-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-blue-700"
          >
            + Add Service
          </button>
        </div>

        {services.length === 0 ? (
          <div role="status" className="flex flex-col items-center justify-center gap-3 py-12 text-center">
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
        ) : (
          <>
            <div role="status" aria-live="polite" className={`flex items-center gap-2 text-sm font-medium ${systemStatus.textClassName}`}>
              <span className={`h-2 w-2 rounded-full ${systemStatus.dotClassName}`} aria-hidden="true" />
              {systemStatus.message}
            </div>

            <SummaryCards services={services} />

            <div className="overflow-x-auto rounded-lg border border-gray-200">
              <table className="w-full min-w-[40rem] border-collapse">
                <caption className="sr-only">Registered monitored services</caption>
                <thead>
                  <tr className="bg-gray-50">
                    <th scope="col" className="px-4 py-2.5 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                      Name
                    </th>
                    <th scope="col" className="px-4 py-2.5 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                      Status
                    </th>
                    <th scope="col" className="px-4 py-2.5 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                      Health URL
                    </th>
                    <th scope="col" className="px-4 py-2.5 text-right text-xs font-semibold uppercase tracking-wide text-gray-500">
                      Actions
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
                      <td className="px-4 py-3">
                        <div className="flex justify-end gap-2">
                          <button
                            type="button"
                            aria-label={`Edit ${service.name}`}
                            onClick={() => {
                              setActionError(null)
                              setFormState({ mode: 'edit', service })
                            }}
                            className="rounded-md border border-gray-300 px-2.5 py-1 text-xs font-medium text-gray-700 hover:bg-gray-50"
                          >
                            Edit
                          </button>
                          <button
                            type="button"
                            aria-label={`Delete ${service.name}`}
                            onClick={() => {
                              setActionError(null)
                              setDeleting(service)
                            }}
                            className="rounded-md border border-red-200 px-2.5 py-1 text-xs font-medium text-red-700 hover:bg-red-50"
                          >
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </div>
    </>
  )
}
