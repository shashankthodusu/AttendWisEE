import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import PaginationControls from '../components/PaginationControls.jsx'
import api from '../api/axios.js'
import { useAuth } from '../context/AuthContext.jsx'
import { toast } from 'react-toastify'

const LEAVE_TYPES = ['SICK', 'CASUAL', 'EARNED', 'MATERNITY', 'PATERNITY', 'UNPAID']
const STATUSES = ['PENDING', 'APPROVED', 'REJECTED', 'CANCELLED']

export default function LeaveRequests() {
  const { user } = useAuth()
  const isManagerOrAdmin = user.role === 'ADMIN' || user.role === 'MANAGER'

  const [records, setRecords] = useState([])
  const [pageInfo, setPageInfo] = useState({ pageNumber: 0, totalPages: 0 })
  const [filters, setFilters] = useState({ status: '', leaveType: '' })
  const [form, setForm] = useState({ leaveType: 'CASUAL', startDate: '', endDate: '', reason: '' })
  const [document, setDocument] = useState(null)

  const loadData = async (page = 0) => {
    const params = { page, size: 8, sortBy: 'appliedOn', direction: 'desc' }
    if (filters.status) params.status = filters.status
    if (filters.leaveType) params.leaveType = filters.leaveType
    const { data } = await api.get('/leaves', { params })
    setRecords(data.content)
    setPageInfo({ pageNumber: data.pageNumber, totalPages: data.totalPages })
  }

  useEffect(() => { loadData(0) }, [filters])

  const handleApply = async (e) => {
    e.preventDefault()
    if (!form.startDate || !form.endDate) {
      toast.error('Start and end dates are required')
      return
    }
    try {
      if (document) {
        const fd = new FormData()
        fd.append('request', JSON.stringify(form))
        fd.append('document', document)
        await api.post('/leaves/with-document', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
      } else {
        await api.post('/leaves', form)
      }
      toast.success('Leave request submitted')
      setForm({ leaveType: 'CASUAL', startDate: '', endDate: '', reason: '' })
      setDocument(null)
      loadData(0)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to apply for leave')
    }
  }

  const handleDecision = async (id, status) => {
    const remarks = window.prompt(`Remarks for ${status.toLowerCase()} (optional):`) || ''
    try {
      await api.put(`/leaves/${id}/decision`, { status, decisionRemarks: remarks })
      toast.success(`Leave ${status.toLowerCase()}`)
      loadData(pageInfo.pageNumber)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update leave request')
    }
  }

  const handleCancel = async (id) => {
    if (!window.confirm('Cancel this leave request?')) return
    try {
      await api.put(`/leaves/${id}/cancel`)
      toast.success('Leave request cancelled')
      loadData(pageInfo.pageNumber)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to cancel')
    }
  }

  const badgeClass = (status) => {
    if (status === 'APPROVED') return 'badge-success'
    if (status === 'REJECTED') return 'badge-danger'
    if (status === 'PENDING') return 'badge-warning'
    return 'badge-neutral'
  }

  return (
    <AppLayout title="Leave Requests">
      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <h4>Apply for Leave</h4>
        <form onSubmit={handleApply} style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <div className="form-group">
            <label>Leave Type</label>
            <select value={form.leaveType} onChange={(e) => setForm({ ...form, leaveType: e.target.value })}>
              {LEAVE_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
          <div className="form-group"><label>Start Date</label><input type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} /></div>
          <div className="form-group"><label>End Date</label><input type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} /></div>
          <div className="form-group" style={{ flex: 1, minWidth: 180 }}>
            <label>Reason</label>
            <input value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} />
          </div>
          <div className="form-group">
            <label>Document (optional)</label>
            <input type="file" onChange={(e) => setDocument(e.target.files[0])} />
          </div>
          <button className="btn btn-accent">Apply</button>
        </form>
      </div>

      <div className="toolbar">
        <select value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value })}>
          <option value="">All Statuses</option>
          {STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
        </select>
        <select value={filters.leaveType} onChange={(e) => setFilters({ ...filters, leaveType: e.target.value })}>
          <option value="">All Types</option>
          {LEAVE_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
        </select>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr>
              <th>Employee</th><th>Type</th><th>Dates</th><th>Days</th><th>Status</th><th>Applied On</th><th></th>
            </tr>
          </thead>
          <tbody>
            {records.map((l) => (
              <tr key={l.id}>
                <td>{l.employeeName}<br /><span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>{l.department}</span></td>
                <td>{l.leaveType}</td>
                <td>{l.startDate} &rarr; {l.endDate}</td>
                <td>{l.numberOfDays}</td>
                <td><span className={`badge ${badgeClass(l.status)}`}>{l.status}</span></td>
                <td>{new Date(l.appliedOn).toLocaleDateString()}</td>
                <td style={{ display: 'flex', gap: '0.35rem' }}>
                  {isManagerOrAdmin && l.status === 'PENDING' && (
                    <>
                      <button className="btn btn-accent" onClick={() => handleDecision(l.id, 'APPROVED')}>Approve</button>
                      <button className="btn btn-danger" onClick={() => handleDecision(l.id, 'REJECTED')}>Reject</button>
                    </>
                  )}
                  {!isManagerOrAdmin && l.status === 'PENDING' && (
                    <button className="btn btn-outline" onClick={() => handleCancel(l.id)}>Cancel</button>
                  )}
                </td>
              </tr>
            ))}
            {records.length === 0 && (
              <tr><td colSpan={7} style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>No leave requests found</td></tr>
            )}
          </tbody>
        </table>
        <PaginationControls pageNumber={pageInfo.pageNumber} totalPages={pageInfo.totalPages} onPageChange={loadData} />
      </div>
    </AppLayout>
  )
}
