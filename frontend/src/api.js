// Vite proxies /api to Spring Boot. Cookies stay on the browser's origin.
export async function request(path, method = 'GET', body, signal) {
  const headers = {}
  if (method !== 'GET') {
    // Obtain a fresh token for each write. Spring rotates it on login/logout.
    const token = await request('/auth/csrf')
    headers[token.headerName] = token.token
  }
  const form = body instanceof URLSearchParams
  if (body && !form) headers['Content-Type'] = 'application/json'
  const response = await fetch('/api' + path, {
    method, signal, headers, credentials: 'same-origin',
    body: form ? body : JSON.stringify(body)
  })
  if (response.status === 204) return null
  const data = await response.json().catch(() => null)
  if (!response.ok || !data) {
    if (response.status === 401 && path !== '/auth/login' && path !== '/auth/me') {
      window.dispatchEvent(new Event('session-ended'))
    }
    const fields = Object.entries(data?.fields ?? {}).map(([key, value]) => key + ' ' + value)
    const message = response.status === 401 ? 'Email or password is incorrect.'
      : response.status === 403 ? 'Your session changed. Refresh the page and try again.'
      : 'Could not reach the API. Check Spring Boot on port 8080.'
    const error = new Error(fields.join(', ') || data?.message || message)
    error.status = response.status
    throw error
  }
  return data
}
