import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import PaginationControls from '../components/PaginationControls.jsx'
import api from '../api/axios.js'
import { toast } from 'react-toastify'

export default function Employees() {
  const [records, setRecords] = useState([])
  const [pageInfo, setPageInfo] = useState({ pageNumber: 0, totalPages: 0 })
  const [keyword, setKeyword] = useState('')
  const [department, setDepartment] = useState('')
  const [sortBy, setSortBy] = useState('fullName')
  const [editing, setEditing] = useState(null)
  const [editForm, setEditForm] = useState({});

  const loadData = async (page = 0) => {
    const params = { page, size: 8, sortBy, direction: 'asc' }
    if (keyword) params.keyword = keyword
    if (department) params.department = department
    const { data } = await api.get('/employees', { params })
    setRecords(data.content)
    setPageInfo({ pageNumber: data.pageNumber, totalPages: data.totalPages })
  }

  useEffect(() => { loadData(0) }, [keyword, department, sortBy])

  const startEdit = (emp) => {
    setEditing(emp.id)
    setEditForm({
      fullName: emp.fullName, department: emp.department, designation: emp.designation,
      phone: emp.phone || '', annualLeaveBalance: emp.annualLeaveBalance
    })
  }

  const saveEdit = async (id) => {
    try {
      await api.put(`/employees/${id}`, editForm)
      toast.success('Employee updated')
      setEditing(null)
      loadData(pageInfo.pageNumber)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update employee')
    }
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this employee record? This cannot be undone.')) return
    try {
      await api.delete(`/employees/${id}`)
      toast.success('Employee deleted')
      loadData(pageInfo.pageNumber)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to delete employee')
    }
  }

  return (
    <AppLayout title="Employees">
      <div className="toolbar">
        <input placeholder="Search by name or designation..." value={keyword} onChange={(e) => setKeyword(e.target.value)} style={{ minWidth: 240 }} />
        <input placeholder="Filter by department" value={department} onChange={(e) => setDepartment(e.target.value)} />
        <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
          <option value="fullName">Sort by Name</option>
          <option value="department">Sort by Department</option>
          <option value="joiningDate">Sort by Joining Date</option>
        </select>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr>
              <th>Name</th><th>Department</th><th>Designation</th><th>Phone</th><th>Leave Balance</th><th></th>
            </tr>
          </thead>
          <tbody>
            {records.map((emp) => (
              <tr key={emp.id}>
                {editing === emp.id ? (
                  <>
                    <td><input value={editForm.fullName} onChange={(e) => setEditForm({ ...editForm, fullName: e.target.value })} /></td>
                    <td><input value={editForm.department} onChange={(e) => setEditForm({ ...editForm, department: e.target.value })} /></td>
                    <td><input value={editForm.designation} onChange={(e) => setEditForm({ ...editForm, designation: e.target.value })} /></td>
                    <td><input value={editForm.phone} onChange={(e) => setEditForm({ ...editForm, phone: e.target.value })} /></td>
                    <td><input type="number" value={editForm.annualLeaveBalance} onChange={(e) => setEditForm({ ...editForm, annualLeaveBalance: Number(e.target.value) })} style={{ width: 70 }} /></td>
                    <td style={{ display: 'flex', gap: '0.35rem' }}>
                      <button className="btn btn-accent" onClick={() => saveEdit(emp.id)}>Save</button>
                      <button className="btn btn-outline" onClick={() => setEditing(null)}>Cancel</button>
                    </td>
                  </>
                ) : (
                  <>
                    <td>{emp.fullName}<br /><span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>{emp.username}</span></td>
                    <td>{emp.department}</td>
                    <td>{emp.designation}</td>
                    <td>{emp.phone || '-'}</td>
                    <td>{emp.annualLeaveBalance}</td>
                    <td style={{ display: 'flex', gap: '0.35rem' }}>
                      <button className="btn btn-outline" onClick={() => startEdit(emp)}>Edit</button>
                      <button className="btn btn-danger" onClick={() => handleDelete(emp.id)}>Delete</button>
                    </td>
                  </>
                )}
              </tr>
            ))}
            {records.length === 0 && (
              <tr><td colSpan={6} style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>No employees found</td></tr>
            )}
          </tbody>
        </table>
        <PaginationControls pageNumber={pageInfo.pageNumber} totalPages={pageInfo.totalPages} onPageChange={loadData} />
      </div>
    </AppLayout>
  )
}
