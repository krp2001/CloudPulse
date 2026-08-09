import { useState } from 'react'
import { AlertList } from './components/AlertList'
import { ServiceActivity } from './components/ServiceActivity'
import { ServiceList } from './components/ServiceList'

function App() {
  const [refreshKey, setRefreshKey] = useState(0)

  return (
    <div className="min-h-screen bg-gray-50">
      <a
        href="#dashboard-content"
        className="fixed left-4 top-3 z-50 -translate-y-20 rounded-md bg-blue-700 px-4 py-2 text-sm font-semibold text-white transition-transform focus:translate-y-0"
      >
        Skip to dashboard content
      </a>
      <header className="sticky top-0 z-10 border-b border-gray-200 bg-white/90 backdrop-blur">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-4 py-3 sm:px-6">
          <div className="flex items-center gap-2">
            <span className="h-2.5 w-2.5 rounded-full bg-blue-500" aria-hidden="true" />
            <h1 className="text-lg font-bold text-gray-900">CloudPulse</h1>
          </div>
          <button
            type="button"
            onClick={() => setRefreshKey((key) => key + 1)}
            aria-controls="dashboard-content"
            className="flex items-center gap-1.5 rounded-md border border-gray-300 px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50"
          >
            <svg
              className="h-4 w-4"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth={2}
              aria-hidden="true"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M16.023 9.348h4.992v-.001M2.985 19.644v-4.992m0 0h4.992m-4.993 0l3.181 3.183a8.25 8.25 0 0013.803-3.7M4.031 9.865a8.25 8.25 0 0113.803-3.7l3.181 3.182m0-4.991v4.99"
              />
            </svg>
            Refresh
          </button>
        </div>
      </header>

      <div className="mx-auto max-w-4xl px-4 pb-16 pt-6 sm:px-6">
        <p className="mb-6 text-gray-500">Cloud service health monitoring &amp; alert dashboard</p>
        <main id="dashboard-content" className="space-y-6">
          <section aria-labelledby="services-heading" className="rounded-lg border border-gray-200 bg-white p-4 shadow-sm sm:p-6">
            <h2 id="services-heading" className="mb-4 text-xl font-semibold text-gray-900">Services</h2>
            <ServiceList key={refreshKey} />
          </section>
          <section aria-labelledby="alerts-heading" className="rounded-lg border border-gray-200 bg-white p-4 shadow-sm sm:p-6">
            <h2 id="alerts-heading" className="mb-4 text-xl font-semibold text-gray-900">Active Alerts</h2>
            <AlertList key={refreshKey} />
          </section>
          <section aria-labelledby="service-detail-heading" className="rounded-lg border border-gray-200 bg-white p-4 shadow-sm sm:p-6">
            <h2 id="service-detail-heading" className="mb-4 text-xl font-semibold text-gray-900">Service Detail</h2>
            <ServiceActivity key={refreshKey} />
          </section>
        </main>
      </div>
    </div>
  )
}

export default App
