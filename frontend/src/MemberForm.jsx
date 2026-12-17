import React, { useEffect, useRef, useState } from 'react'
import { X } from 'lucide-react'

export default function MemberForm({ onClose, onSave }) {
  const dialog = useRef(null)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  useEffect(() => {
    const element = dialog.current
    element.showModal()
    return () => element.close()
  }, [])

  async function submit(event) {
    event.preventDefault()
    const values = Object.fromEntries(new FormData(event.currentTarget))
    setSaving(true)
    try {
      await onSave({ ...values, yearsOfService: Number(values.yearsOfService),
        monthlySalary: Number(values.monthlySalary) })
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  return <dialog ref={dialog} onCancel={e => { e.preventDefault(); if (!saving) onClose() }} aria-labelledby="new-title">
    <form onSubmit={submit}>
      <div className="line"><h2 id="new-title">Register a member</h2>
        <button type="button" className="quiet" aria-label="Close" disabled={saving} onClick={onClose}><X size={19}/></button>
      </div>
      <p>Use fictional details for this exercise.</p>
      <label>Full name<input name="name" required maxLength="100" autoFocus/></label>
      <label>Date of birth<input name="birthDate" required type="date"/></label>
      <label>Completed years of service<input name="yearsOfService" required type="number" step="1" min="0" max="60"/></label>
      <label>Monthly salary (₹)<input name="monthlySalary" required type="number" min="0.01" max="9999999999.99" step="0.01"/></label>
      {error && <p role="alert">{error}</p>}
      <button disabled={saving}>{saving ? 'Saving…' : 'Register member'}</button>
    </form>
  </dialog>
}
