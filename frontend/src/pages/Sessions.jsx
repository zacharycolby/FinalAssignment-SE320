import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { Brain, Clock, ChevronRight, Play, History } from 'lucide-react'

export default function Sessions() {
  const [modules, setModules] = useState([])
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(true)
  const [starting, setStarting] = useState(false)
  const [tab, setTab] = useState('library')
  const navigate = useNavigate()

  useEffect(() => {
    Promise.all([
      api.get('/api/sessions/modules'),
      api.get('/api/sessions')
    ]).then(([mods, hist]) => {
      setModules(mods.data)
      setHistory(hist.data)
    }).catch(console.error).finally(() => setLoading(false))
  }, [])

  const startSession = async (moduleId = null) => {
    setStarting(true)
    try {
      const res = await api.post(`/api/sessions/start${moduleId ? `?moduleId=${moduleId}` : ''}`)
      navigate(`/sessions/${res.data.sessionId}`)
    } catch (err) {
      alert('Could not start session: ' + (err.response?.data?.message || err.message))
    } finally {
      setStarting(false)
    }
  }

  const categoryColors = {
    FOUNDATION: 'blue', AWARENESS: 'purple', RESTRUCTURING: 'indigo',
    BEHAVIORAL: 'green', COPING: 'teal'
  }

  if (loading) return <div className="flex items-center justify-center h-full text-gray-500">Loading...</div>

  return (
    <div className="p-8 max-w-4xl mx-auto">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Therapy Sessions</h1>
          <p className="text-gray-500 mt-1">Choose a module or start an open session</p>
        </div>
        <button onClick={() => startSession(null)} disabled={starting}
          className="btn-primary flex items-center gap-2 disabled:opacity-50">
          <Play className="w-4 h-4" />
          {starting ? 'Starting...' : 'Open Session'}
        </button>
      </div>

      {/* Tabs */}
      <div className="flex gap-1 bg-gray-100 p-1 rounded-xl mb-6 w-fit">
        {['library', 'history'].map(t => (
          <button key={t} onClick={() => setTab(t)}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors capitalize
              ${tab === t ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-500 hover:text-gray-700'}`}>
            {t === 'library' ? <span className="flex items-center gap-2"><Brain className="w-4 h-4" />Module Library</span>
              : <span className="flex items-center gap-2"><History className="w-4 h-4" />Session History</span>}
          </button>
        ))}
      </div>

      {tab === 'library' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {modules.map(module => (
            <div key={module.id} className="card hover:shadow-md transition-shadow">
              <div className="flex items-start justify-between mb-3">
                <span className={`text-xs font-medium px-2.5 py-1 rounded-full bg-${categoryColors[module.category] || 'gray'}-100 text-${categoryColors[module.category] || 'gray'}-700`}>
                  {module.category}
                </span>
                <div className="flex items-center gap-1 text-gray-400 text-xs">
                  <Clock className="w-3.5 h-3.5" />
                  {module.durationMinutes} min
                </div>
              </div>
              <h3 className="font-semibold text-gray-900 mb-1">{module.title}</h3>
              <p className="text-sm text-gray-500 mb-4 line-clamp-2">{module.description}</p>
              <button onClick={() => startSession(module.id)} disabled={starting}
                className="flex items-center gap-2 text-sm text-blue-600 font-medium hover:text-blue-700 disabled:opacity-50">
                <Play className="w-4 h-4" />
                Start this module
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          ))}
        </div>
      )}

      {tab === 'history' && (
        <div className="space-y-3">
          {history.length === 0
            ? <div className="card text-center text-gray-500">No sessions yet. Start your first one!</div>
            : history.map(session => (
              <div key={session.sessionId} className="card flex items-center justify-between">
                <div>
                  <p className="font-medium text-gray-900">{session.moduleTitle}</p>
                  <p className="text-sm text-gray-500 mt-0.5">
                    {new Date(session.startedAt).toLocaleDateString()} · {session.status}
                  </p>
                  {session.summary && (
                    <p className="text-sm text-gray-600 mt-1 line-clamp-1">{session.summary}</p>
                  )}
                </div>
                <span className={`text-xs font-medium px-2.5 py-1 rounded-full
                  ${session.status === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                    session.status === 'ACTIVE' ? 'bg-blue-100 text-blue-700' : 'bg-gray-100 text-gray-600'}`}>
                  {session.status}
                </span>
              </div>
            ))}
        </div>
      )}
    </div>
  )
}
