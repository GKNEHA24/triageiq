import { useState } from 'react'
import type { FormEvent } from 'react'

type Failure = {
  id: number
  reportId: number
  project: string
  testName: string
  errorMessage: string | null
}

function App() {
  const [token, setToken] = useState<string | null>(null)
  const [error, setError] = useState('')
  const [failures, setFailures] = useState<Failure[]>([])

  async function loadFailures(accessToken: string) {
    const res = await fetch('/api/v1/failures', {
      headers: { Authorization: `Bearer ${accessToken}` },
    })
    if (!res.ok) throw new Error('Could not load failures')
    setFailures(await res.json())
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
      await loadFailures(data.accessToken)
    } catch {
      setError('Something went wrong. Is the API running?')
    }
  }

  function handleLogout() {
    setToken(null)
    setFailures([])
  }

  if (!token) {
    return (
      <main style={{ padding: 24, fontFamily: 'sans-serif', maxWidth: 360 }}>
        <h1>TriageIQ</h1>
        <form onSubmit={handleLogin}>
          <p>
            <input name="username" placeholder="Username" defaultValue="admin" />
          </p>
          <p>
            <input name="password" type="password" placeholder="Password" />
          </p>
          <button type="submit">Log in</button>
        </form>
        {error && <p style={{ color: 'crimson' }}>{error}</p>}
      </main>
    )
  }

  return (
    <main style={{ padding: 24, fontFamily: 'sans-serif' }}>
      <h1>TriageIQ</h1>
      <button onClick={handleLogout}>Log out</button>
      <h2>Failures</h2>
      {failures.length === 0 ? (
        <p>No failures yet.</p>
      ) : (
        <table cellPadding={8} style={{ borderCollapse: 'collapse' }}>
          <thead>
            <tr>
              <th align="left">Project</th>
              <th align="left">Test</th>
              <th align="left">Error</th>
            </tr>
          </thead>
          <tbody>
            {failures.map((f) => (
              <tr key={f.id} style={{ borderTop: '1px solid #ddd' }}>
                <td>{f.project}</td>
                <td>{f.testName}</td>
                <td>{f.errorMessage}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </main>
  )
}

export default App
