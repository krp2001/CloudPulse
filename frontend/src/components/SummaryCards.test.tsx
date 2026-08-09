import { render, screen, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import type { MonitoredService, ServiceStatus } from '../types'
import { SummaryCards } from './SummaryCards'

function service(id: string, currentStatus: ServiceStatus): MonitoredService {
  return {
    id,
    name: `Service ${id}`,
    healthUrl: `http://localhost/${id}/health`,
    monitorType: 'HTTP',
    currentStatus,
    enabled: true,
    checkIntervalSeconds: 15,
    activeEvaluationStrategy: 'NORMAL',
    createdAt: '2026-08-01T12:00:00Z',
    lastCheckedAt: null,
  }
}

function expectCount(label: string, count: number) {
  const labelElement = screen.getByText(label)
  const card = labelElement.parentElement

  if (!card) throw new Error(`Summary card for ${label} was not rendered`)
  expect(within(card).getByText(String(count))).toBeInTheDocument()
}

describe('SummaryCards', () => {
  it('counts services in every lifecycle status', () => {
    render(
      <SummaryCards
        services={[
          service('1', 'HEALTHY'),
          service('2', 'HEALTHY'),
          service('3', 'DEGRADED'),
          service('4', 'DOWN'),
          service('5', 'RECOVERED'),
        ]}
      />,
    )

    expectCount('Healthy', 2)
    expectCount('Degraded', 1)
    expectCount('Down', 1)
    expectCount('Recovered', 1)
    expectCount('Unknown', 0)
  })
})
