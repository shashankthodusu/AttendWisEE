import React from 'react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function Sidebar() {
  const { user } = useAuth()
  if (!user) return null

  const isManagerOrAdmin = user.role === 'ADMIN' || user.role === 'MANAGER'

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <span className="dot" /> AttendWise
      </div>
      <nav>
        <NavLink to="/dashboard" className={({isActive}) => isActive ? 'active' : ''}>Dashboard</NavLink>
        <NavLink to="/attendance" className={({isActive}) => isActive ? 'active' : ''}>Attendance</NavLink>
        <NavLink to="/leaves" className={({isActive}) => isActive ? 'active' : ''}>Leave Requests</NavLink>
        {isManagerOrAdmin && (
          <NavLink to="/employees" className={({isActive}) => isActive ? 'active' : ''}>Employees</NavLink>
        )}
        <NavLink to="/reports" className={({isActive}) => isActive ? 'active' : ''}>Reports</NavLink>
        {user.role === 'ADMIN' && (
          <NavLink to="/audit-logs" className={({isActive}) => isActive ? 'active' : ''}>Audit Logs</NavLink>
        )}
        <NavLink to="/profile" className={({isActive}) => isActive ? 'active' : ''}>Profile</NavLink>
      </nav>
    </aside>
  )
}
