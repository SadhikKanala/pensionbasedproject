import React, { useEffect, useState } from 'react'
import { Waves, Plus, Search, ChevronRight, Check, ArrowRight, RotateCw } from 'lucide-react'
import MemberForm from './MemberForm'
import { request } from './api'

const money = amount => new Intl.NumberFormat('en-IN', {
  style: 'currency', currency: 'INR', minimumFractionDigits: 0, maximumFractionDigits: 2
}).format(amount)
const code = id => 'M-' + String(id).padStart(4, '0')
const statusText = { SUBMITTED: 'Submitted', APPROVED: 'Approved', REJECTED: 'Rejected' }

function MemberDetail({ member, claim, onSubmit, onClaims, busy }) {
  const [estimate, setEstimate] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => {
    const controller = new AbortController()
    request('/members/' + member.id + '/estimate', 'GET', undefined, controller.signal)
      .then(setEstimate).catch(e => { if (e.name !== 'AbortError') setError(e.message) })
    return () => controller.abort()
  }, [member.id])

  return <article className="panel detail">
    <div className="line"><h2>{member.name}</h2><small>{code(member.id)}</small></div>
    <dl>
      <div><dt>Age</dt><dd>{estimate ? estimate.age + ' years' : '—'}</dd></div>
      <div><dt>Service</dt><dd>{member.yearsOfService} years</dd></div>
      <div><dt>Monthly salary</dt><dd>{money(member.monthlySalary)}</dd></div>
    </dl>
    {error && <p role="alert">{error}</p>}
    {!estimate && !error && <p role="status">Checking eligibility…</p>}
    {estimate && <>
      <div className="estimate">
        <div className="line">Estimated monthly pension
          <span className="pill">{estimate.eligible ? 'Eligible' : 'Ineligible'}</span>
        </div>
        <strong>{money(estimate.monthlyPension)}</strong>
        {estimate.eligible ? <p>{money(member.monthlySalary)} × {member.yearsOfService} years × 1.5%<br/>Capped at 60% of monthly salary.</p> :
          <p>{estimate.reason}.</p>}
      </div>
      <div className="line action">
        {claim ? <><span>Claim #{claim.id} · {statusText[claim.status]}</span>
          <button className="secondary" onClick={onClaims}>View claims <ArrowRight size={16}/></button></> :
          <button disabled={busy || !estimate.eligible} onClick={onSubmit}>Submit claim <ArrowRight size={16}/></button>}
      </div>
    </>}
  </article>
}

function Claims({ claims, decide, busy, back }) {
  const [filter, setFilter] = useState('ALL')
  const [confirm, setConfirm] = useState(null)
  const items = claims.filter(c => filter === 'ALL' || c.status === filter)
  return <section className="panel claims">
    <div className="line"><h2>Claim history</h2>
      <select aria-label="Filter by status" value={filter} onChange={e => setFilter(e.target.value)}>
        <option value="ALL">All statuses</option>
        {Object.entries(statusText).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
      </select>
    </div>
    {!items.length && <div className="empty"><p>{claims.length ? 'No matching claims.' : 'No claims yet. Choose an eligible member to submit the first claim.'}</p>
      <button className="secondary" onClick={back}>View members</button></div>}
    {items.map(c => <div className="claim" key={c.id}>
      <div><b>{c.memberName}</b><small>#{c.id} · {code(c.memberId)} · {new Date(c.submittedAt).toLocaleDateString('en-IN')}</small></div>
      <div>{money(c.monthlyPension)} / month</div>
      <span className={'pill ' + c.status}>{statusText[c.status]}</span>
      {c.status === 'SUBMITTED' && (confirm?.id === c.id ?
        <div className="buttons">
          <button disabled={busy} className="secondary" onClick={() => setConfirm(null)}>Cancel</button>
          <button disabled={busy} onClick={() => { decide(c.id, confirm.status); setConfirm(null) }}>
            {confirm.status === 'APPROVED' ? 'Confirm approval' : 'Confirm rejection'}
          </button>
        </div> :
        <div className="buttons">
          <button disabled={busy} className="secondary" onClick={() => setConfirm({ id: c.id, status: 'REJECTED' })}>Reject</button>
          <button disabled={busy} onClick={() => setConfirm({ id: c.id, status: 'APPROVED' })}>Approve</button>
        </div>)}
    </div>)}
  </section>
}

export default function Dashboard({ user, onLogout }) {
  const [members, setMembers] = useState([])
  const [claims, setClaims] = useState([])
  const [selected, setSelected] = useState(null)
  const [page, setPage] = useState('Members')
  const [query, setQuery] = useState('')
  const [formOpen, setFormOpen] = useState(false)
  const [busy, setBusy] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const pending = claims.filter(c => c.status === 'SUBMITTED').length
  const shown = members.filter(m => (m.name + ' ' + code(m.id)).toLowerCase().includes(query.trim().toLowerCase()))
  const member = shown.find(m => m.id === selected) ?? shown[0]

  async function refresh() {
    setBusy(true); setError(''); setNotice('')
    try {
      const [people, history] = await Promise.all([request('/members'), request('/claims')])
      setMembers(people); setClaims(history)
    } catch (e) { setError(e.message) } finally { setBusy(false) }
  }
  useEffect(() => { refresh() }, [])

  async function register(data) {
    const saved = await request('/members', 'POST', data)
    setMembers(old => [...old, saved]); setSelected(saved.id); setQuery('')
    setFormOpen(false); setNotice('Member registered.'); setError('')
  }

  async function changeClaim(id, status) {
    setBusy(true); setError(''); setNotice('')
    try {
      const saved = status ? await request('/claims/' + id + '/decision', 'PATCH', { status })
        : await request('/claims', 'POST', { memberId: id })
      setClaims(old => status ? old.map(c => c.id === saved.id ? saved : c) : [saved, ...old])
      setNotice('Claim #' + saved.id + ' ' + statusText[saved.status].toLowerCase() + '.')
      setPage('Claims')
    } catch (e) { setError(e.message) } finally { setBusy(false) }
  }
  function navigate(next) { setPage(next); setNotice('') }

  return <>
    <header><div className="wrap top">
      <div className="brand"><Waves size={27}/> Harbor</div>
      <nav>{['Members', 'Claims'].map(tab => <button key={tab} aria-pressed={page === tab}
        onClick={() => navigate(tab)}>{tab}{tab === 'Claims' && pending > 0 && <span>{pending}</span>}</button>)}</nav>
      <div className="account"><small>{user.fullName}</small><button onClick={onLogout}>Sign out</button></div>
    </div></header>
    <main className="wrap">
      <div className="line heading"><h1>{page === 'Members' ? 'Pension members' : 'Pension claims'}</h1>
        <div className="buttons"><button className="secondary" aria-label="Refresh data" title="Refresh data" disabled={busy} onClick={refresh}><RotateCw size={17}/></button>
          {page === 'Members' && <button disabled={busy} onClick={() => setFormOpen(true)}><Plus size={18}/>Add member</button>}
        </div>
      </div>
      {notice && <p className="notice" role="status"><Check size={16}/>{notice}</p>}
      {error && <p role="alert">{error} Refresh to reload data.</p>}
      {busy && members.length === 0 ? <p role="status">Loading records…</p> : page === 'Members' ?
        <div className="layout">
          <section className="panel directory">
            <div className="line"><h2>Directory</h2><small>{shown.length} of {members.length}</small></div>
            <label className="search"><Search size={18}/><input type="search" aria-label="Search members" placeholder="Search by name or ID" value={query} onChange={e => setQuery(e.target.value)}/></label>
            <div className="people">{shown.map(m => <button key={m.id} aria-pressed={m.id === member?.id} onClick={() => setSelected(m.id)}>
              <span className="avatar">{m.name.split(/\s+/).slice(0,2).map(s => s[0]).join('').toUpperCase()}</span>
              <span>{m.name}<small>{code(m.id)}</small></span><ChevronRight size={17}/>
            </button>)}</div>
            {!shown.length && <p>{query ? 'No matches. Try another name.' : 'No members loaded.'}</p>}
          </section>
          {member && <MemberDetail key={member.id} member={member} claim={claims.find(c => c.memberId === member.id)}
            onSubmit={() => changeClaim(member.id)} onClaims={() => navigate('Claims')} busy={busy}/>}
        </div> :
        <Claims claims={claims} decide={changeClaim} busy={busy} back={() => navigate('Members')}/>}
      <footer>Fictional plan · One claim per member · Decisions are final in this exercise.</footer>
    </main>
    {formOpen && <MemberForm onSave={register} onClose={() => setFormOpen(false)}/>}
  </>
}
