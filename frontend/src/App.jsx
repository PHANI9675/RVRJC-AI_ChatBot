import { useState, useEffect, useRef, useCallback } from 'react'
import Sidebar from './components/Sidebar'
import ChatHeader from './components/ChatHeader'
import MessageList from './components/MessageList'
import ChatInput from './components/ChatInput'
import { sendMessage, loadHistory, clearSession } from './services/api'
import { generateUUID } from './utils/format'

export default function App() {
  const [messages, setMessages]     = useState([])
  const [isLoading, setIsLoading]   = useState(false)
  const [sidebarOpen, setSidebar]   = useState(false)
  const [sessionId, setSessionId]   = useState(
    () => localStorage.getItem('rvrjc_session') || generateUUID()
  )
  const bottomRef = useRef(null)

  // Persist session id & load history on first mount
  useEffect(() => {
    localStorage.setItem('rvrjc_session', sessionId)
    loadHistory(sessionId)
      .then(history => {
        if (history?.length) {
          setMessages(history.map(m => ({
            id: m.id,
            role: m.role,
            content: m.content,
            timestamp: m.timestamp,
          })))
        }
      })
      .catch(() => {}) // new or expired session — silence
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  // Scroll to bottom whenever messages or loading state changes
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, isLoading])

  const handleSend = useCallback(async (text) => {
    if (!text.trim() || isLoading) return

    setMessages(prev => [...prev, {
      id: Date.now(),
      role: 'user',
      content: text,
      timestamp: new Date().toISOString(),
    }])
    setIsLoading(true)

    try {
      const data = await sendMessage(sessionId, text)

      if (data.sessionId && data.sessionId !== sessionId) {
        setSessionId(data.sessionId)
        localStorage.setItem('rvrjc_session', data.sessionId)
      }

      setMessages(prev => [...prev, {
        id: Date.now() + 1,
        role: 'assistant',
        content: data.message,
        timestamp: new Date().toISOString(),
      }])
    } catch {
      setMessages(prev => [...prev, {
        id: Date.now() + 1,
        role: 'assistant',
        content: "I'm having trouble connecting right now. Please try again in a moment.",
        timestamp: new Date().toISOString(),
      }])
    } finally {
      setIsLoading(false)
    }
  }, [sessionId, isLoading])

  const handleNewChat = useCallback(async () => {
    try { await clearSession(sessionId) } catch { /* ignore */ }
    const id = generateUUID()
    setSessionId(id)
    localStorage.setItem('rvrjc_session', id)
    setMessages([])
  }, [sessionId])

  const handleQuickQuestion = useCallback((q) => {
    setSidebar(false)
    handleSend(q)
  }, [handleSend])

  return (
    <div className="app-layout">
      {sidebarOpen && (
        <div className="sidebar-overlay" onClick={() => setSidebar(false)} />
      )}

      <Sidebar
        isOpen={sidebarOpen}
        onNewChat={handleNewChat}
        onQuickQuestion={handleQuickQuestion}
      />

      <main className="chat-main">
        <ChatHeader
          onToggleSidebar={() => setSidebar(o => !o)}
          onClear={handleNewChat}
        />
        <MessageList
          messages={messages}
          isLoading={isLoading}
          onQuickQuestion={handleQuickQuestion}
          bottomRef={bottomRef}
        />
        <ChatInput onSend={handleSend} disabled={isLoading} />
      </main>
    </div>
  )
}
