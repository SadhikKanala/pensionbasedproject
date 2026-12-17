import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import AuthForm from './AuthForm'
import Dashboard from './Dashboard'
import { request } from './api'
import './style.css'
import './auth.css'

function App() {
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(true)
  const [problem, setProblem] = useState('')
  const [notice, setNotice] = useState('')

  // A reload clears React state. Ask the server whether a valid session exists.
  useEffect(() => {
    request('/auth/me').then(setUser).catch(error => {
      if (error.status !== 401) setProblem(error.message)
    }).finally(() => setChecking(false))

    function expired() {
      setUser(null)
      setNotice('Your session ended. Please sign in again.')
    }
    window.addEventListener('session-ended', expired)
    return () => window.removeEventListener('session-ended', expired)
  }, [])

  async function signOut() {
    try {
      await request('/auth/logout', 'POST')
      setProblem('')
      setUser(null)
      setNotice('You have signed out.')
    } catch (error) {
      setProblem('Sign out failed. ' + error.message)
    }
  }

  if (checking) return <main className="wrap"><p role="status">Checking session…</p></main>
  return <>
    {problem && <p role="alert">{problem} <button onClick={() => location.reload()}>Retry</button></p>}
    {user ? <Dashboard user={user} onLogout={signOut}/> :
      <AuthForm notice={notice} onLogin={account => { setUser(account); setProblem('') }}/>}
  </>
}
createRoot(document.getElementById('root')).render(<App/>)
