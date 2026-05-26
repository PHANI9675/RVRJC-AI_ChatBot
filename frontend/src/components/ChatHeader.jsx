export default function ChatHeader({ onToggleSidebar, onClear }) {
  return (
    <header className="chat-header">
      <button className="sidebar-toggle" onClick={onToggleSidebar} aria-label="Toggle sidebar">
        <span /><span /><span />
      </button>

      <div className="header-info">
        <div className="bot-avatar-small">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
            <circle cx="12" cy="8" r="4" /><path d="M8 14h8M9 20h6M12 12v2" />
          </svg>
        </div>
        <div>
          <h1 className="header-title">RVR-BOT</h1>
          <span className="header-status">
            <span className="status-dot" /> Online · RAG enabled
          </span>
        </div>
      </div>

      <button className="btn-clear" onClick={onClear}>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
          <polyline points="3 6 5 6 21 6" />
          <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a1 1 0 011-1h4a1 1 0 011 1v2" />
        </svg>
        Clear
      </button>
    </header>
  )
}
