import React from 'react'

export default function PaginationControls({ pageNumber, totalPages, onPageChange }) {
  if (totalPages <= 1) return null

  return (
    <div className="pagination">
      <button className="btn btn-outline" disabled={pageNumber === 0} onClick={() => onPageChange(pageNumber - 1)}>
        Prev
      </button>
      <span style={{ fontSize: '0.85rem', color: 'var(--color-text-muted)' }}>
        Page {pageNumber + 1} of {totalPages}
      </span>
      <button className="btn btn-outline" disabled={pageNumber + 1 >= totalPages} onClick={() => onPageChange(pageNumber + 1)}>
        Next
      </button>
    </div>
  )
}
