import { formatText, formatTime } from '../utils/format'

export default function Message({ role, content, timestamp }) {
  const isUser = role === 'user'

  return (
    <div className={`message-row ${isUser ? 'user' : 'bot'}`}>
      {!isUser && <div className="avatar bot">RB</div>}

      <div style={{ display: 'flex', flexDirection: 'column', maxWidth: '72%' }}>
        <div
          className={`bubble ${isUser ? 'user' : 'bot'}`}
          dangerouslySetInnerHTML={{ __html: formatText(content) }}
        />
        <div className={`message-time${isUser ? ' text-right' : ''}`}>
          {formatTime(timestamp)}
        </div>
      </div>

      {isUser && <div className="avatar user">You</div>}
    </div>
  )
}
