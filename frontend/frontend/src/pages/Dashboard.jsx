import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import api from '../api/axios.js'
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Legend } from 'recharts'

const STATUS_COLORS = {
  PRESENT: '#2A9D8F', ABSENT: '#E63946', HALF_DAY: '#F4A261', ON_LEAVE: '#2E4372', LATE: '#8D99AE',
  PENDING: '#F4A261', APPROVED: '#2A9D8F', REJECTED: '#E63946', CANCELLED: '#8D99AE'
}

export default function Dashboard() {
  const [stats, setStats] = useState(null)
  const [attendanceSummary, setAttendanceSummary] = useState([])
  const [leaveSummary, setLeaveSummary] = useState([])

  useEffect(() => {
    api.get('/dashboard/stats').then((res) => setStats(res.data)).catch(() => {})
    api.get('/reports/attendance-summary').then((res) => {
      setAttendanceSummary(Object.entries(res.data).map(([name, value]) => ({ name, value })))
    }).catch(() => {})
    api.get('/reports/leave-summary').then((res) => {
      setLeaveSummary(Object.entries(res.data).map(([name, value]) => ({ name, value })))
    }).catch(() => {})
  }, [])

  return (
    <AppLayout title="Dashboard">
      {stats && (
        <div className="stat-grid">
          <div className="stat-card"><div className="label">Total Employees</div><div className="value">{stats.totalEmployees}</div></div>
          <div className="stat-card" style={{ borderLeftColor: '#2A9D8F' }}><div className="label">Present Today</div><div className="value">{stats.presentToday}</div></div>
          <div className="stat-card" style={{ borderLeftColor: '#E63946' }}><div className="label">Absent Today</div><div className="value">{stats.absentToday}</div></div>
          <div className="stat-card" style={{ borderLeftColor: '#2E4372' }}><div className="label">On Leave Today</div><div className="value">{stats.onLeaveToday}</div></div>
          <div className="stat-card" style={{ borderLeftColor: '#F4A261' }}><div className="label">Pending Leaves</div><div className="value">{stats.pendingLeaveRequests}</div></div>
          <div className="stat-card"><div className="label">Attendance % (MTD)</div><div className="value">{stats.attendancePercentageThisMonth}%</div></div>
        </div>
      )}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem' }}>
        <div className="card">
          <h4>Today's Attendance Breakdown</h4>
          <ResponsiveContainer width="100%" height={280}>
            <PieChart>
              <Pie data={attendanceSummary} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90} label>
                {attendanceSummary.map((entry, idx) => (
                  <Cell key={idx} fill={STATUS_COLORS[entry.name] || '#8D99AE'} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h4>Leave Requests by Status</h4>
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={leaveSummary}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" tick={{ fontSize: 12 }} />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="value" radius={[6, 6, 0, 0]}>
                {leaveSummary.map((entry, idx) => (
                  <Cell key={idx} fill={STATUS_COLORS[entry.name] || '#2EC4B6'} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </AppLayout>
  )
}
