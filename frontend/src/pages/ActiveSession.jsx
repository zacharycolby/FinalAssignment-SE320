import { useState, useEffect, useRef } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import api from '../services/api'
import { Send, X, Bot, User, Loader2 } from 'lucide-react'

export default function ActiveSession() {
  const { sessionId } = useParams()
  const navigate = useNavigate()
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [ending, setEnding] = useState(false)
  const [summary, setSummary] = useState(null)
  const bottomRef = useRef(null)

  useEffect(() => {
    api.get(`/api/sessions/${sessionId}/history`)
      .then(res => setMessages(res.data))
      .catch(console.error)
  }, [sessionId])

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const sendMessage = async () => {
    if (!input.trim() || loading) return
    const userMsg = { role: 'USER', content: input, createdAt: new Date().toISOString() }
    setMessages(prev => [...prev, userMsg])
    setInput('')
    setLoading(true)
    try {
      const res = await api.post(`/api/sessions/${sessionId}/chat`, { message: userMsg.content })
      setMessages(prev => [...prev, {
        role: 'ASSISTANT', content: res.data.response, createdAt: res.data.timestamp
      }])
    } catch (err) {
      setMessages(prev => [...prev, {
        role: 'ASSISTANT', content: 'Sorry, I had trouble responding. Please try again.', createdAt: new Date().toISOString()
      }])
    } finally {
      setLoading(false)
    }
  }

  const endSession = async () => {
    setEnding(true)
    try {
      const res = await api.post(`/api/sessions/${sessionId}/end`)
      setSummary(res.data)
    } catch (err) {
      alert('Error ending session')
    } finally {
      setEnding(false)
    }
  }

  if (summary) {
    return (
      <div className="flex items-center justify-center h-full p-8">
        <div className="card max-w-lg w-full text-center">
          <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <span className="text-3xl">✅</span>
          </div>
          <h2 className="text-xl font-bold text-gray-900 mb-2">Session Complete</h2>
          <p className="text-gray-500 text-sm mb-4">{summary.messageCount} messages exchanged</p>
          <div className="bg-blue-50 rounded-xl p-4 text-left mb-6">
            <p className="text-sm font-medium text-blue-900 mb-1">Session Summary</p>
            <p className="text-sm text-blue-800">{summary.summary}</p>
          </div>
          <button onClick={() => navigate('/sessions')} className="btn-primary w-full">
            Back to Sessions
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="flex flex-col h-full">
      {/* Header */}
      <div className="bg-white border-b border-gray-100 px-6 py-4 flex items-center justify-between shadow-sm">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 bg-blue-100 rounded-xl flex items-center justify-center">
            <Bot className="w-5 h-5 text-blue-600" />
          </div>
          <div>
            <p className="font-semibold text-gray-900 text-sm">AI Therapy Assistant</p>
            <p className="text-xs text-green-500">● Online</p>
          </div>
        </div>
        <button onClick={endSession} disabled={ending}
          className="flex items-center gap-2 text-sm text-red-600 hover:bg-red-50 px-3 py-2 rounded-xl transition-colors disabled:opacity-50">
          <X className="w-4 h-4" />
          {ending ? 'Ending...' : 'End Session'}
        </button>
      </div>

      {/* Messages */}
      <div className="flex-1 overflow-y-auto p-6 space-y-4">
        {messages.length === 0 && (
          <div className="text-center text-gray-400 mt-12">
            <Bot className="w-12 h-12 mx-auto mb-3 opacity-30" />
            <p className="text-sm">Loading your session...</p>
          </div>
        )}
        {messages.map((msg, i) => (
          <div key={i} className={`flex gap-3 ${msg.role === 'USER' ? 'flex-row-reverse' : ''}`}>
            <div className={`w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0
              ${msg.role === 'USER' ? 'bg-blue-600' : 'bg-gray-100'}`}>
              {msg.role === 'USER'
                ? <User className="w-4 h-4 text-white" />
                : <Bot className="w-4 h-4 text-gray-600" />}
            </div>
            <div className={`max-w-[75%] px-4 py-3 rounded-2xl text-sm leading-relaxed
              ${msg.role === 'USER'
                ? 'bg-blue-600 text-white rounded-tr-sm'
                : 'bg-white border border-gray-100 text-gray-800 rounded-tl-sm shadow-sm'}`}>
              {msg.content}
            </div>
          </div>
        ))}
        {loading && (
          <div className="flex gap-3">
            <div className="w-8 h-8 rounded-full bg-gray-100 flex items-center justify-center">
              <Bot className="w-4 h-4 text-gray-600" />
            </div>
            <div className="bg-white border border-gray-100 rounded-2xl rounded-tl-sm px-4 py-3 shadow-sm">
              <Loader2 className="w-4 h-4 text-gray-400 animate-spin" />
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {/* Input */}
      <div className="bg-white border-t border-gray-100 p-4">
        <div className="flex gap-3 max-w-4xl mx-auto">
          <textarea
            className="textarea flex-1 resize-none text-sm"
            rows={2}
            placeholder="Share what's on your mind..."
            value={input}
            onChange={e => setInput(e.target.value)}
            onKeyDown={e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); sendMessage() } }}
          />
          <button onClick={sendMessage} disabled={loading || !input.trim()}
            className="btn-primary px-4 self-end disabled:opacity-50">
            <Send className="w-4 h-4" />
          </button>
        </div>
        <p className="text-center text-xs text-gray-400 mt-2">Press Enter to send · Shift+Enter for new line</p>
      </div>
    </div>
  )
}
