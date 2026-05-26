const QUICK_TOPICS = [
  { label: 'Admissions',    q: 'How do I apply for admission to RVRJC?' },
  { label: 'Departments',   q: 'What departments and courses are offered at RVRJC?' },
  { label: 'Fee Structure', q: 'What is the fee structure at RVRJC?' },
  { label: 'Placements',    q: 'Tell me about placement opportunities at RVRJC.' },
  { label: 'Hostel',        q: 'What hostel facilities are available at RVRJC?' },
  { label: 'Scholarships',  q: 'What scholarships are available for students?' },
  { label: 'EAPCET Cutoff', q: 'What is the EAPCET cutoff for CSE at RVRJC?' },
  { label: 'Contact Info',  q: 'How can I contact RVRJC admissions office?' },
]

export default function Sidebar({ isOpen, onNewChat, onQuickQuestion }) {
  return (
    <aside className={`sidebar${isOpen ? ' open' : ''}`}>
      <div className="sidebar-header">
        <div className="college-logo">
          <div className="logo-circle">RVR<span>JC</span></div>
        </div>
        <h2 className="college-name">RVRJC</h2>
        <p className="college-subtitle">AI Enquiry Assistant</p>
      </div>

      <div className="sidebar-body">
        <button className="btn-new-chat" onClick={onNewChat}>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5">
            <line x1="12" y1="5" x2="12" y2="19" /><line x1="5" y1="12" x2="19" y2="12" />
          </svg>
          New Conversation
        </button>

        <div className="quick-links">
          <p className="section-label">Quick Topics</p>
          {QUICK_TOPICS.map(({ label, q }) => (
            <button key={label} className="quick-chip" onClick={() => onQuickQuestion(q)}>
              {label}
            </button>
          ))}
        </div>
      </div>

      <div className="sidebar-footer">
        <div className="accreditation-badges">
          {['NAAC A+', 'NBA', 'AICTE', 'JNTUK'].map(b => (
            <span key={b} className="badge">{b}</span>
          ))}
        </div>
        <p className="footer-note">Est. 1985 · Guntur, AP</p>
      </div>
    </aside>
  )
}
