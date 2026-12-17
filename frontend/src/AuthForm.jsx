import React, { useState } from 'react'
import { ArrowRight, Eye, EyeOff, Waves } from 'lucide-react'
import { request } from './api'

export default function AuthForm({ onLogin, notice }) {
  const [registering, setRegistering] = useState(false)
  const [email, setEmail] = useState('')
  const [visible, setVisible] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState(notice)

  function switchMode(create, text = '') {
    setRegistering(create)
    setVisible(false)
    setError('')
    setMessage(text)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const password = fields.get('password')
    const address = email.trim()
    setBusy(true)
    setError('')
    setMessage('')
    try {
      if (registering) {
        // AuthController expects a JSON RegisterRequest.
        await request('/auth/register', 'POST', {
          fullName: fields.get('fullName').trim(), email: address, password
        })
        switchMode(false, 'Account created. Enter your password to sign in.')
      } else {
        // Spring Security's form login filter reads URL-encoded parameters.
        await request('/auth/login', 'POST', new URLSearchParams({ email: address, password }))
        const account = await request('/auth/me')
        onLogin(account)
      }
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  return <main className="access">
    <section className="welcome">
      <div className="brand"><Waves size={30}/>Sadhik Pension Project</div>
      <h1>Sadhik Pension Project<br/>workspace</h1>
      <div className="landscape" aria-hidden="true">
        <div className="sun"/><div className="ridge"/><div className="hill"/>
        <div className="water"/><div className="shore"/>
      </div>
    </section>
    <section className="authPanel">
      <form key={String(registering)} onSubmit={handleSubmit}>
        <h2>{registering ? 'Create your account' : 'Sign in'}</h2>
        {message && <p role="status" className="notice">{message}</p>}
        {registering && <label>Full name<input required name="fullName" autoComplete="name" maxLength={100} placeholder="Your name"/></label>}
        <label>Email address<input type="email" name="email" autoComplete="username" required
          maxLength={254} value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com"/></label>
        <label>Password
          <span className="passwordField">
            <input name="password" type={visible ? 'text' : 'password'} required
              autoComplete={registering ? 'new-password' : 'current-password'}
              minLength={registering ? 12 : undefined} maxLength={72}/>
            <button type="button" className="quiet" aria-label={visible ? 'Hide password' : 'Show password'}
              onClick={() => setVisible(!visible)}>{visible ? <EyeOff size={18}/> : <Eye size={18}/>}</button>
          </span>
          {registering && <small>Use at least 12 characters and up to 72 UTF-8 bytes.</small>}
        </label>
        {error && <p role="alert">{error}</p>}
        <button className="primary" disabled={busy}>{busy ? 'Please wait…' : registering ? 'Create account' : 'Sign in'}<ArrowRight size={18}/></button>
        <p className="switch">{registering ? 'Already registered?' : 'New to Harbor?'}{' '}
          <button type="button" disabled={busy} onClick={() => switchMode(!registering)}>{registering ? 'Sign in' : 'Create account'}</button>
        </p>
        <small className="training">Practice portal. Use fictional details and a unique test password. Accounts reset when the demo server restarts.</small>
      </form>
    </section>
  </main>
}
