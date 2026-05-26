import Message from './Message'
import TypingIndicator from './TypingIndicator'
import WelcomeCard from './WelcomeCard'

export default function MessageList({ messages, isLoading, onQuickQuestion, bottomRef }) {
  return (
    <section className="chat-messages">
      {messages.length === 0 && !isLoading && (
        <WelcomeCard onQuickQuestion={onQuickQuestion} />
      )}

      {messages.map(msg => (
        <Message
          key={msg.id}
          role={msg.role}
          content={msg.content}
          timestamp={msg.timestamp}
        />
      ))}

      {isLoading && <TypingIndicator />}

      <div ref={bottomRef} />
    </section>
  )
}
