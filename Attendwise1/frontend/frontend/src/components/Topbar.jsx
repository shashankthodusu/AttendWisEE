import React from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function Topbar({ title }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <header className="topbar">
      <h3 style={{ margin: 0 }}>{title}</h3>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
        <span style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
          {user?.username} <span className="badge badge-neutral">{user?.role}</span>
        </span>
        <button className="btn btn-outline" onClick={handleLogout}>Logout</button>
      </div>
    </header>
  )
}
