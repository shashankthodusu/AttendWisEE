import React, { useEffect, useState } from 'react'
import AppLayout from '../components/AppLayout.jsx'
import PaginationControls from '../components/PaginationControls.jsx'
import api from '../api/axios.js'

export default function AuditLogs() {
  const [records, setRecords] = useState([])
  const [pageInfo, setPageInfo] = useState({ pageNumber: 0, totalPages: 0 })

  const loadData = async (page = 0) => {
    const { data } = await api.get('/audit-logs', { params: { page, size: 12 } })
    setRecords(data.content)
    setPageInfo({ pageNumber: data.pageNumber, totalPages: data.totalPages })
  }

  useEffect(() => { loadData(0) }, [])

  return (
    <AppLayout title="Audit Logs">
      <div className="card">
        <table>
          <thead><tr><th>Timestamp</th><th>User</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
          <tbody>
            {records.map((log) => (
              <tr key={log.id}>
                <td>{new Date(log.timestamp).toLocaleString()}</td>
                <td>{log.username}</td>
                <td><span className="badge badge-neutral">{log.action}</span></td>
                <td>{log.entityName} {log.entityId ? `#${log.entityId}` : ''}</td>
                <td>{log.details}</td>
              </tr>
            ))}
            {records.length === 0 && (
              <tr><td colSpan={5} style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>No activity recorded yet</td></tr>
            )}
          </tbody>
        </table>
        <PaginationControls pageNumber={pageInfo.pageNumber} totalPages={pageInfo.totalPages} onPageChange={loadData} />
      </div>
    </AppLayout>
  )
}
