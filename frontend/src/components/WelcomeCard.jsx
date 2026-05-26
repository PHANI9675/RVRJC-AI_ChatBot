const CHIPS = [
  { label: 'How to apply?',  q: 'How do I apply for admission to RVRJC?' },
  { label: 'Courses offered',q: 'What are the courses offered at RVRJC?' },
  { label: 'Placements',     q: 'What is the placement record of RVRJC?' },
  { label: 'Hostel info',    q: 'Tell me about hostel facilities at RVRJC.' },
]

export default function WelcomeCard({ onQuickQuestion }) {
  return (
    <div className="welcome-card">
      <div className="welcome-bot-icon">
        <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
          <rect x="3" y="11" width="18" height="10" rx="2" />
          <path d="M12 3v4M8 11V7a4 4 0 018 0v4" />
          <circle cx="9" cy="16" r="1" fill="currentColor" />
          <circle cx="15" cy="16" r="1" fill="currentColor" />
        </svg>
      </div>
      <h2>Hello! I'm RVR-BOT</h2>
      <p>
        Your AI-powered guide to{' '}
        <strong>RVR &amp; JC College of Engineering</strong>, Guntur.
      </p>
      <p className="welcome-sub">
        Ask me anything — admissions, courses, fees, placements, campus life, and more!
      </p>
      <div className="welcome-chips">
        {CHIPS.map(({ label, q }) => (
          <button key={label} className="quick-chip-sm" onClick={() => onQuickQuestion(q)}>
            {label}
          </button>
        ))}
      </div>
    </div>
  )
}
