import { useState } from 'react'
import type { FormEvent } from 'react'

type Failure = {
  id: number
  reportId: number
  project: string
  testName: string
  errorMessage: string | null
}

type FailureGroup = {
  fingerprint: string
  count: number
  sampleMessage: string | null
  distinctTests: number
}

type FlakyTest = {
  testName: string
  runs: number
  passes: number
  failures: number
  failureRate: number
}

async function getJson<T>(url: string, token: string): Promise<T | null> {
  const res = await fetch(url, { headers: { Authorization: `Bearer ${token}` } })
  if (res.status === 401) return null
  if (!res.ok) throw new Error('Request failed')
  return res.json()
}

function App() {
  const [token, setToken] = useState<string | null>(null)
  const [error, setError] = useState('')
  const [groups, setGroups] = useState<FailureGroup[]>([])
  const [flaky, setFlaky] = useState<FlakyTest[]>([])
  const [failures, setFailures] = useState<Failure[]>([])

  async function loadData(accessToken: string) {
    const [g, fl, f] = await Promise.all([
      getJson<FailureGroup[]>('/api/v1/failure-groups', accessToken),
      getJson<FlakyTest[]>('/api/v1/flaky-tests', accessToken),
      getJson<Failure[]>('/api/v1/failures', accessToken),
    ])
    if (g === null || fl === null || f === null) {
      setToken(null)
      setError('Session expired. Please log in again.')
      return
    }
    setGroups(g)
    setFlaky(fl)
    setFailures(f)
  }

  async function handleLogin(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setError('')
    const form = new FormData(e.currentTarget)
    try {
      const res = await fetch('/api/v1/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          username: form.get('username'),
          password: form.get('password'),
        }),
      })
      if (!res.ok) {
        setError('Wrong username or password')
        return
      }
      const data = await res.json()
      setToken(data.accessToken)
      await loadData(data.accessToken)
    } catch {
      setError('Something went wrong. Is the API running?')
    }
  }

  async function handleRefresh() {
    if (!token) return
    try {
      await loadData(token)
    } catch {
      setError('Could not refresh. Is the API running?')
    }
  }

  function handleLogout() {
    setToken(null)
    setGroups([])
    setFlaky([])
    setFailures([])
  }

  if (!token) {
    return (
      <main className="login">
        <form className="card login-card" onSubmit={handleLogin}>
          <h1>TriageIQ</h1>
          <p className="muted">Log in to see your test failures.</p>
          <label>
            Username
            <input name="username" defaultValue="admin" autoComplete="username" />
          </label>
          <label>
            Password
            <input name="password" type="password" autoComplete="current-password" />
          </label>
          <button className="btn primary" type="submit">Log in</button>
          {error && <p className="error">{error}</p>}
        </form>
      </main>
    )
  }

  return (
    <div>
      <header className="topbar">
        <h1>TriageIQ</h1>
        <div className="actions">
          <button className="btn" onClick={handleRefresh}>Refresh</button>
          <button className="btn" onClick={handleLogout}>Log out</button>
        </div>
      </header>
      {error && <p className="error">{error}</p>}

      <section className="card">
        <h2>Groups <span className="muted">failures with the same cause</span></h2>
        {groups.length === 0 ? (
          <p className="muted">No groups yet.</p>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead>
                <tr>
                  <th>Cause</th>
                  <th className="num">Failures</th>
                  <th className="num">Tests affected</th>
                </tr>
              </thead>
              <tbody>
                {groups.map((g) => (
                  <tr key={g.fingerprint}>
                    <td>{g.sampleMessage ?? '(no message)'}</td>
                    <td className="num"><span className="badge">{g.count}</span></td>
                    <td className="num">{g.distinctTests}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card">
        <h2>Flaky tests <span className="muted">passed in some runs and failed in others</span></h2>
        {flaky.length === 0 ? (
          <p className="muted">No flaky tests found.</p>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead>
                <tr>
                  <th>Test</th>
                  <th className="num">Runs</th>
                  <th className="num">Failures</th>
                  <th className="num">Failure rate</th>
                </tr>
              </thead>
              <tbody>
                {flaky.map((t) => (
                  <tr key={t.testName}>
                    <td className="mono">{t.testName}</td>
                    <td className="num">{t.runs}</td>
                    <td className="num">{t.failures}</td>
                    <td className="num">
                      <span className="badge">{Math.round(t.failureRate * 100)}%</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card">
        <h2>Failures</h2>
        {failures.length === 0 ? (
          <p className="muted">No failures yet.</p>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead>
                <tr>
                  <th>Project</th>
                  <th>Test</th>
                  <th>Error</th>
                </tr>
              </thead>
              <tbody>
                {failures.map((f) => (
                  <tr key={f.id}>
                    <td>{f.project}</td>
                    <td className="mono">{f.testName}</td>
                    <td>{f.errorMessage}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}

export default App
