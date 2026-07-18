import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import PaginationControls from '../components/PaginationControls.jsx'
import api from '../api/axios.js'
import { useAuth } from '../context/AuthContext.jsx'
import { toast } from 'react-toastify'

const STATUS_OPTIONS = ['PRESENT', 'ABSENT', 'HALF_DAY', 'ON_LEAVE', 'LATE']

export default function Attendance() {
  const { user } = useAuth()
  const isManagerOrAdmin = user.role === 'ADMIN' || user.role === 'MANAGER'

  const [records, setRecords] = useState([])
  const [pageInfo, setPageInfo] = useState({ pageNumber: 0, totalPages: 0 })
  const [filters, setFilters] = useState({ status: '', startDate: '', endDate: '' })
  const [sortBy, setSortBy] = useState('date')
  const [direction, setDirection] = useState('desc')

  const [form, setForm] = useState({ date: '', checkIn: '', checkOut: '', status: 'PRESENT', remarks: '' })

  const loadData = async (page = 0) => {
    const params = { page, size: 8, sortBy, direction }
    if (filters.status) params.status = filters.status
    if (filters.startDate) params.startDate = filters.startDate
    if (filters.endDate) params.endDate = filters.endDate
    const { data } = await api.get('/attendance', { params })
    setRecords(data.content)
    setPageInfo({ pageNumber: data.pageNumber, totalPages: data.totalPages })
  }

  useEffect(() => { loadData(0) }, [filters, sortBy, direction])

  const handleMark = async (e) => {
    e.preventDefault()
    if (!form.date || !form.status) {
      toast.error('Date and status are required')
      return
    }
    try {
      await api.post('/attendance', form)
      toast.success('Attendance marked successfully')
      setForm({ date: '', checkIn: '', checkOut: '', status: 'PRESENT', remarks: '' })
      loadData(0)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to mark attendance')
    }
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this attendance record?')) return
    try {
      await api.delete(`/attendance/${id}`)
      toast.success('Record deleted')
      loadData(pageInfo.pageNumber)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to delete')
    }
  }

  const badgeClass = (status) => {
    if (status === 'PRESENT') return 'badge-success'
    if (status === 'ABSENT') return 'badge-danger'
    if (status === 'ON_LEAVE') return 'badge-neutral'
    return 'badge-warning'
  }

  return (
    <AppLayout title="Attendance">
      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <h4>Mark Attendance</h4>
        <form onSubmit={handleMark} style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <div className="form-group"><label>Date</label><input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} /></div>
          <div className="form-group"><label>Check In</label><input type="time" value={form.checkIn} onChange={(e) => setForm({ ...form, checkIn: e.target.value })} /></div>
          <div className="form-group"><label>Check Out</label><input type="time" value={form.checkOut} onChange={(e) => setForm({ ...form, checkOut: e.target.value })} /></div>
          <div className="form-group">
            <label>Status</label>
            <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
              {STATUS_OPTIONS.map(s => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div className="form-group" style={{ flex: 1, minWidth: 150 }}>
            <label>Remarks</label>
            <input value={form.remarks} onChange={(e) => setForm({ ...form, remarks: e.target.value })} />
          </div>
          <button className="btn btn-accent">Mark</button>
        </form>
      </div>

      <div className="toolbar">
        <select value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value })}>
          <option value="">All Statuses</option>
          {STATUS_OPTIONS.map(s => <option key={s} value={s}>{s}</option>)}
        </select>
        <input type="date" value={filters.startDate} onChange={(e) => setFilters({ ...filters, startDate: e.target.value })} />
        <input type="date" value={filters.endDate} onChange={(e) => setFilters({ ...filters, endDate: e.target.value })} />
        <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
          <option value="date">Sort by Date</option>
          <option value="status">Sort by Status</option>
        </select>
        <button className="btn btn-outline" onClick={() => setDirection(direction === 'asc' ? 'desc' : 'asc')}>
          {direction === 'asc' ? 'Ascending' : 'Descending'}
        </button>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr>
              {isManagerOrAdmin && <th>Employee</th>}
              <th>Date</th><th>Check In</th><th>Check Out</th><th>Status</th><th>Remarks</th>
              {isManagerOrAdmin && <th></th>}
            </tr>
          </thead>
          <tbody>
            {records.map((r) => (
              <tr key={r.id}>
                {isManagerOrAdmin && <td>{r.employeeName}<br /><span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>{r.department}</span></td>}
                <td>{r.date}</td>
                <td>{r.checkIn || '-'}</td>
                <td>{r.checkOut || '-'}</td>
                <td><span className={`badge ${badgeClass(r.status)}`}>{r.status}</span></td>
                <td>{r.remarks || '-'}</td>
                {isManagerOrAdmin && <td><button className="btn btn-danger" onClick={() => handleDelete(r.id)}>Delete</button></td>}
              </tr>
            ))}
            {records.length === 0 && (
              <tr><td colSpan={6} style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>No attendance records found</td></tr>
            )}
          </tbody>
        </table>
        <PaginationControls pageNumber={pageInfo.pageNumber} totalPages={pageInfo.totalPages} onPageChange={loadData} />
      </div>
    </AppLayout>
  )
}
