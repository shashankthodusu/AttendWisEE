import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import api from '../api/axios.js'
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from 'recharts'

export default function Reports() {
  const [attendanceByEmployee, setAttendanceByEmployee] = useState([])
  const [leaveByType, setLeaveByType] = useState([])

  useEffect(() => {
    api.get('/reports/attendance-by-employee').then((res) => {
      setAttendanceByEmployee(Object.entries(res.data).map(([name, value]) => ({ name, value })))
    }).catch(() => {})
    api.get('/reports/leave-by-type').then((res) => {
      setLeaveByType(Object.entries(res.data).map(([name, value]) => ({ name, value })))
    }).catch(() => {})
  }, [])

  return (
    <AppLayout title="Reports">
      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <h4>Attendance % by Employee (Last 30 Days)</h4>
        <ResponsiveContainer width="100%" height={320}>
          <BarChart data={attendanceByEmployee}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="name" tick={{ fontSize: 11 }} interval={0} angle={-20} textAnchor="end" height={70} />
            <YAxis unit="%" />
            <Tooltip />
            <Bar dataKey="value" fill="#2EC4B6" radius={[6, 6, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      <div className="card">
        <h4>Leave Requests by Type</h4>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={leaveByType}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="name" tick={{ fontSize: 12 }} />
            <YAxis allowDecimals={false} />
            <Tooltip />
            <Bar dataKey="value" radius={[6, 6, 0, 0]}>
              {leaveByType.map((_, idx) => <Cell key={idx} fill={idx % 2 === 0 ? '#1B2A4A' : '#2E4372'} />)}
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>
    </AppLayout>
  )
}
