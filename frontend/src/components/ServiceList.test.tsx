import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import {
  deleteService,
  getServices,
  registerService,
  updateService,
} from '../api/services'
import type { MonitoredService } from '../types'
import { ServiceList } from './ServiceList'

vi.mock('../api/services', () => ({
  deleteService: vi.fn(),
  getServices: vi.fn(),
  registerService: vi.fn(),
  updateService: vi.fn(),
}))

const mockedDeleteService = vi.mocked(deleteService)
const mockedGetServices = vi.mocked(getServices)
const mockedRegisterService = vi.mocked(registerService)
const mockedUpdateService = vi.mocked(updateService)

function service(overrides: Partial<MonitoredService> = {}): MonitoredService {
  return {
    id: 'service-1',
    name: 'Payments API',
    healthUrl: 'http://localhost:8081/health',
    monitorType: 'HTTP',
    currentStatus: 'HEALTHY',
    enabled: true,
    checkIntervalSeconds: 15,
    activeEvaluationStrategy: 'NORMAL',
    createdAt: '2026-08-01T12:00:00Z',
    lastCheckedAt: '2026-08-08T12:00:00Z',
    ...overrides,
  }
}

async function confirmDelete(user: ReturnType<typeof userEvent.setup>) {
  const heading = await screen.findByText('Delete service')
  const modal = heading.parentElement

  if (!modal) throw new Error('Delete confirmation was not rendered')
  await user.click(within(modal).getByRole('button', { name: 'Delete' }))
}

describe('ServiceList', () => {
  beforeEach(() => {
    vi.resetAllMocks()
  })

  it('shows a loading state while services are being fetched', () => {
    mockedGetServices.mockImplementation(() => new Promise(() => undefined))

    render(<ServiceList />)

    expect(screen.getByText('Loading services…')).toBeInTheDocument()
  })

  it('shows the empty state when no services are registered', async () => {
    mockedGetServices.mockResolvedValue([])

    render(<ServiceList />)

    expect(await screen.findByText('No services registered yet.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '+ Add Service' })).toBeEnabled()
  })

  it('shows an API error when the service list cannot be loaded', async () => {
    mockedGetServices.mockRejectedValue(new Error('Backend unavailable'))

    render(<ServiceList />)

    expect(await screen.findByText(/Could not load services: Backend unavailable/)).toBeInTheDocument()
  })

  it('renders registered services and their current statuses', async () => {
    mockedGetServices.mockResolvedValue([
      service(),
      service({ id: 'service-2', name: 'Legacy API', currentStatus: 'DEGRADED' }),
    ])

    render(<ServiceList />)

    expect(await screen.findByText('Payments API')).toBeInTheDocument()
    expect(screen.getByText('Legacy API')).toBeInTheDocument()
    const serviceTable = screen.getByRole('table')
    expect(within(serviceTable).getByText('Healthy')).toBeInTheDocument()
    expect(within(serviceTable).getByText('Degraded')).toBeInTheDocument()
    expect(screen.getByText('1 service needs attention')).toBeInTheDocument()
  })

  it('registers a service and reloads the list', async () => {
    const user = userEvent.setup()
    const created = service({ name: 'Catalog API', healthUrl: 'http://localhost:8090/health' })
    mockedGetServices.mockResolvedValueOnce([]).mockResolvedValueOnce([created])
    mockedRegisterService.mockResolvedValue(created)

    render(<ServiceList />)

    await user.click(await screen.findByRole('button', { name: '+ Add Service' }))
    await user.type(screen.getByLabelText('Name'), 'Catalog API')
    await user.type(screen.getByLabelText('Health URL'), 'http://localhost:8090/health')
    await user.selectOptions(screen.getByLabelText('Monitor type'), 'HTTP')
    await user.click(screen.getByRole('button', { name: 'Add' }))

    await waitFor(() => {
      expect(mockedRegisterService).toHaveBeenCalledWith({
        name: 'Catalog API',
        healthUrl: 'http://localhost:8090/health',
        monitorType: 'HTTP',
      })
    })
    expect(await screen.findByText('Catalog API')).toBeInTheDocument()
    expect(mockedGetServices).toHaveBeenCalledTimes(2)
  })

  it('keeps the add form open and displays a registration error', async () => {
    const user = userEvent.setup()
    mockedGetServices.mockResolvedValue([])
    mockedRegisterService.mockRejectedValue(new Error('Service name already exists'))

    render(<ServiceList />)

    await user.click(await screen.findByRole('button', { name: '+ Add Service' }))
    await user.type(screen.getByLabelText('Name'), 'Payments API')
    await user.type(screen.getByLabelText('Health URL'), 'http://localhost:8081/health')
    await user.click(screen.getByRole('button', { name: 'Add' }))

    expect(await screen.findByText('Service name already exists')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Add' })).toBeEnabled()
  })

  it('edits a service and reloads the updated row', async () => {
    const user = userEvent.setup()
    const original = service()
    const updated = service({ name: 'Payments Platform', monitorType: 'MOCK' })
    mockedGetServices.mockResolvedValueOnce([original]).mockResolvedValueOnce([updated])
    mockedUpdateService.mockResolvedValue(updated)

    render(<ServiceList />)

    await user.click(await screen.findByRole('button', { name: 'Edit' }))
    const nameInput = screen.getByLabelText('Name')
    await user.clear(nameInput)
    await user.type(nameInput, 'Payments Platform')
    await user.selectOptions(screen.getByLabelText('Monitor type'), 'MOCK')
    await user.click(screen.getByRole('button', { name: 'Save' }))

    await waitFor(() => {
      expect(mockedUpdateService).toHaveBeenCalledWith('service-1', {
        name: 'Payments Platform',
        healthUrl: 'http://localhost:8081/health',
        monitorType: 'MOCK',
      })
    })
    expect(await screen.findByText('Payments Platform')).toBeInTheDocument()
  })

  it('deletes a service after confirmation and reloads the empty state', async () => {
    const user = userEvent.setup()
    mockedGetServices.mockResolvedValueOnce([service()]).mockResolvedValueOnce([])
    mockedDeleteService.mockResolvedValue()

    render(<ServiceList />)

    await user.click(await screen.findByRole('button', { name: 'Delete' }))
    expect(screen.getByText('Delete "Payments API"? This cannot be undone.')).toBeInTheDocument()
    await confirmDelete(user)

    await waitFor(() => expect(mockedDeleteService).toHaveBeenCalledWith('service-1'))
    expect(await screen.findByText('No services registered yet.')).toBeInTheDocument()
  })

  it('shows the backend message when deleting a service with history fails', async () => {
    const user = userEvent.setup()
    mockedGetServices.mockResolvedValue([service()])
    mockedDeleteService.mockRejectedValue(
      new Error('Cannot delete a service with monitoring history. Disable it instead.'),
    )

    render(<ServiceList />)

    await user.click(await screen.findByRole('button', { name: 'Delete' }))
    await confirmDelete(user)

    expect(
      await screen.findByText('Cannot delete a service with monitoring history. Disable it instead.'),
    ).toBeInTheDocument()
    expect(screen.getByText('Payments API')).toBeInTheDocument()
  })
})
