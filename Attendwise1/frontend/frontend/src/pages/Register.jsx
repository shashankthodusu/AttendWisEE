import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { toast } from 'react-toastify'

export default function Register() {
  const { register, loading } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    username: '', email: '', password: '', fullName: '', department: '', designation: '', phone: ''
  })
  const [errors, setErrors] = useState({})

  const validate = () => {
    const errs = {}
    if (form.username.trim().length < 3) errs.username = 'Username must be at least 3 characters'
    if (!/^\S+@\S+\.\S+$/.test(form.email)) errs.email = 'Enter a valid email'
    if (form.password.length < 6) errs.password = 'Password must be at least 6 characters'
    if (!form.fullName.trim()) errs.fullName = 'Full name is required'
    if (!form.department.trim()) errs.department = 'Department is required'
    if (!form.designation.trim()) errs.designation = 'Designation is required'
    setErrors(errs)
    return Object.keys(errs).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!validate()) return
    try {
      await register(form)
      toast.success('Account created successfully!')
      navigate('/dashboard')
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed')
    }
  }

  const field = (name, label, type = 'text') => (
    <div className="form-group">
      <label>{label}</label>
      <input type={type} value={form[name]} onChange={(e) => setForm({ ...form, [name]: e.target.value })} />
      {errors[name] && <span className="error-text">{errors[name]}</span>}
    </div>
  )

  return (
    <div className="auth-page">
      <div className="auth-card" style={{ maxWidth: 480 }}>
        <h2>Create Account</h2>
        <p style={{ color: 'var(--color-text-muted)', marginTop: 0, marginBottom: '1.5rem' }}>
          Join AttendWise as an employee
        </p>
        <form onSubmit={handleSubmit}>
          {field('fullName', 'Full Name')}
          {field('username', 'Username')}
          {field('email', 'Email', 'email')}
          {field('password', 'Password', 'password')}
          {field('department', 'Department')}
          {field('designation', 'Designation')}
          {field('phone', 'Phone (optional)')}
          <button className="btn btn-primary" style={{ width: '100%', justifyContent: 'center', marginTop: '0.5rem' }} disabled={loading}>
            {loading ? 'Creating account...' : 'Register'}
          </button>
        </form>
        <p style={{ marginTop: '1.25rem', fontSize: '0.85rem', textAlign: 'center' }}>
          Already have an account? <Link to="/login">Sign in</Link>
        </p>
      </div>
    </div>
  )
}
