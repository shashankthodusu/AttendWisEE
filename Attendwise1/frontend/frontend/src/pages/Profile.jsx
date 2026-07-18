import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import api from '../api/axios.js'
import { toast } from 'react-toastify'

export default function Profile() {
  const [profile, setProfile] = useState(null)
  const [form, setForm] = useState({ fullName: '', department: '', designation: '', phone: '' })
  const [imageFile, setImageFile] = useState(null)

  const load = async () => {
    const { data } = await api.get('/profile')
    setProfile(data)
    setForm({ fullName: data.fullName, department: data.department, designation: data.designation, phone: data.phone || '' })
  }

  useEffect(() => { load() }, [])

  const handleSave = async (e) => {
    e.preventDefault()
    try {
      await api.put('/profile', form)
      toast.success('Profile updated')
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update profile')
    }
  }

  const handleImageUpload = async () => {
    if (!imageFile) return
    const fd = new FormData()
    fd.append('file', imageFile)
    try {
      await api.post('/profile/image', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
      toast.success('Profile image updated')
      setImageFile(null)
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to upload image')
    }
  }

  if (!profile) return null

  return (
    <AppLayout title="My Profile">
      <div style={{ display: 'grid', gridTemplateColumns: '280px 1fr', gap: '1.25rem' }}>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{
            width: 120, height: 120, borderRadius: '50%', margin: '0 auto 1rem',
            background: profile.profileImage ? `url(http://localhost:8080${profile.profileImage}) center/cover` : 'var(--color-border)',
            display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '2rem', color: '#fff', fontFamily: 'var(--font-display)'
          }}>
            {!profile.profileImage && profile.fullName?.charAt(0)}
          </div>
          <h4 style={{ marginBottom: 0 }}>{profile.fullName}</h4>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '0.85rem' }}>{profile.designation}</p>
          <input type="file" accept="image/*" onChange={(e) => setImageFile(e.target.files[0])} style={{ marginBottom: '0.5rem', width: '100%' }} />
          <button className="btn btn-accent" style={{ width: '100%', justifyContent: 'center' }} onClick={handleImageUpload}>Upload Photo</button>
        </div>

        <div className="card">
          <h4>Edit Profile</h4>
          <form onSubmit={handleSave}>
            <div className="form-group"><label>Full Name</label><input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></div>
            <div className="form-group"><label>Department</label><input value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} /></div>
            <div className="form-group"><label>Designation</label><input value={form.designation} onChange={(e) => setForm({ ...form, designation: e.target.value })} /></div>
            <div className="form-group"><label>Phone</label><input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></div>
            <div className="form-group"><label>Annual Leave Balance</label><input disabled value={profile.annualLeaveBalance} /></div>
            <button className="btn btn-primary">Save Changes</button>
          </form>
        </div>
      </div>
    </AppLayout>
  )
}
