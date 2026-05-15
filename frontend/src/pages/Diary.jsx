import { useState, useEffect } from 'react'
import api from '../services/api'
import { Plus, Trash2, ChevronDown, ChevronUp, Loader2, BookOpen, ChevronLeft, ChevronRight } from 'lucide-react'

const PAGE_SIZE = 5

function DiaryEntryCard({ entry, onDelete }) {
  const [expanded, setExpanded] = useState(false)
  const reframes = entry.reframingPrompts ? entry.reframingPrompts.split('|').filter(Boolean) : []

  return (
    <div className="card">
      <div className="flex items-start justify-between gap-4">
        <div className="flex-1">
          <p className="text-xs text-gray-400 mb-1">{new Date(entry.createdAt).toLocaleString()}</p>
          <p className="font-medium text-gray-900 text-sm line-clamp-2">{entry.automaticThought}</p>
          <p className="text-xs text-gray-500 mt-1">{entry.emotions}</p>
        </div>
        <div className="flex items-center gap-2 flex-shrink-0">
          <button onClick={() => setExpanded(e => !e)}
            className="text-gray-400 hover:text-gray-600 transition-colors">
            {expanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
          </button>
          <button onClick={() => onDelete(entry.id)}
            className="text-gray-400 hover:text-red-500 transition-colors">
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>

      {expanded && (
        <div className="mt-4 space-y-3 border-t border-gray-50 pt-4">
          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-1">Situation</p>
            <p className="text-sm text-gray-700">{entry.situation}</p>
          </div>
          {entry.aiAnalysis && (
            <div className="bg-blue-50 rounded-xl p-3">
              <p className="text-xs font-semibold text-blue-700 uppercase tracking-wide mb-1">🤖 AI Analysis</p>
              <p className="text-sm text-blue-800">{entry.aiAnalysis}</p>
            </div>
          )}
          {reframes.length > 0 && (
            <div className="bg-green-50 rounded-xl p-3">
              <p className="text-xs font-semibold text-green-700 uppercase tracking-wide mb-2">💡 Reframing Prompts</p>
              <ul className="space-y-1">
                {reframes.map((r, i) => (
                  <li key={i} className="text-sm text-green-800 flex gap-2">
                    <span className="text-green-500 flex-shrink-0">→</span> {r}
                  </li>
                ))}
              </ul>
            </div>
          )}
          {entry.distortions?.length > 0 && (
            <div>
              <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-2">Detected Distortions</p>
              <div className="flex flex-wrap gap-2">
                {entry.distortions.map((d, i) => (
                  <span key={i} className="text-xs bg-orange-100 text-orange-700 px-2.5 py-1 rounded-full">
                    {d.name}
                  </span>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  )
}

function Pagination({ page, totalPages, onPage }) {
  if (totalPages <= 1) return null
  return (
    <div className="flex items-center justify-center gap-3 mt-6">
      <button
        onClick={() => onPage(page - 1)}
        disabled={page === 0}
        className="p-2 rounded-lg border border-gray-200 disabled:opacity-40 hover:bg-gray-50 transition-colors"
        aria-label="Previous page"
      >
        <ChevronLeft className="w-4 h-4 text-gray-600" />
      </button>

      <div className="flex gap-1">
        {Array.from({ length: totalPages }, (_, i) => (
          <button
            key={i}
            onClick={() => onPage(i)}
            className={`w-8 h-8 rounded-lg text-sm font-medium transition-colors ${
              i === page
                ? 'bg-blue-600 text-white'
                : 'border border-gray-200 text-gray-600 hover:bg-gray-50'
            }`}
          >
            {i + 1}
          </button>
        ))}
      </div>

      <button
        onClick={() => onPage(page + 1)}
        disabled={page === totalPages - 1}
        className="p-2 rounded-lg border border-gray-200 disabled:opacity-40 hover:bg-gray-50 transition-colors"
        aria-label="Next page"
      >
        <ChevronRight className="w-4 h-4 text-gray-600" />
      </button>
    </div>
  )
}

export default function Diary() {
  const [entries, setEntries] = useState([])
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState({ situation: '', automaticThought: '', emotions: '' })
  const [page, setPage] = useState(0)

  const fetchEntries = () => {
    api.get('/api/diary').then(res => setEntries(res.data)).catch(console.error).finally(() => setLoading(false))
  }

  useEffect(() => { fetchEntries() }, [])

  const handleSubmit = async () => {
    if (!form.situation || !form.automaticThought || !form.emotions) return
    setSubmitting(true)
    try {
      await api.post('/api/diary', form)
      setForm({ situation: '', automaticThought: '', emotions: '' })
      setShowForm(false)
      setPage(0)
      fetchEntries()
    } catch (err) {
      alert('Error creating entry: ' + (err.response?.data?.message || err.message))
    } finally {
      setSubmitting(false)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this entry?')) return
    await api.delete(`/api/diary/${id}`)
    setEntries(prev => prev.filter(e => e.id !== id))
    // If we deleted the last item on a non-first page, go back one page
    const remaining = entries.filter(e => e.id !== id)
    const newTotalPages = Math.ceil(remaining.length / PAGE_SIZE)
    if (page >= newTotalPages && page > 0) setPage(page - 1)
  }

  const totalPages = Math.ceil(entries.length / PAGE_SIZE)
  const pageEntries = entries.slice(page * PAGE_SIZE, (page + 1) * PAGE_SIZE)

  return (
    <div className="p-8 max-w-3xl mx-auto">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Thought Diary</h1>
          <p className="text-gray-500 mt-1">Record and analyze your automatic thoughts</p>
          {entries.length > 0 && (
            <p className="text-xs text-gray-400 mt-1">{entries.length} total entries</p>
          )}
        </div>
        <button onClick={() => setShowForm(s => !s)} className="btn-primary flex items-center gap-2">
          <Plus className="w-4 h-4" />
          New Entry
        </button>
      </div>

      {/* New entry form */}
      {showForm && (
        <div className="card mb-6 border-blue-100 bg-blue-50/30">
          <h2 className="font-semibold text-gray-900 mb-4">New Thought Record</h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Situation</label>
              <textarea className="textarea" rows={2} placeholder="What happened? Where were you? What were you doing?"
                value={form.situation} onChange={e => setForm(f => ({ ...f, situation: e.target.value }))} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Automatic Thought</label>
              <textarea className="textarea" rows={2} placeholder="What went through your mind? What were you thinking?"
                value={form.automaticThought} onChange={e => setForm(f => ({ ...f, automaticThought: e.target.value }))} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Emotions</label>
              <input className="input" type="text" placeholder="e.g. anxious, sad, angry (rate 0-10)"
                value={form.emotions} onChange={e => setForm(f => ({ ...f, emotions: e.target.value }))} />
            </div>
            <div className="flex gap-3">
              <button onClick={handleSubmit} disabled={submitting}
                className="btn-primary flex items-center gap-2 disabled:opacity-50">
                {submitting ? <><Loader2 className="w-4 h-4 animate-spin" /> Analyzing...</> : 'Save & Analyze with AI'}
              </button>
              <button onClick={() => setShowForm(false)} className="btn-secondary">Cancel</button>
            </div>
          </div>
        </div>
      )}

      {/* Entries list */}
      {loading
        ? <div className="flex justify-center py-12"><Loader2 className="w-6 h-6 text-gray-400 animate-spin" /></div>
        : entries.length === 0
          ? (
            <div className="card text-center py-12">
              <BookOpen className="w-12 h-12 text-gray-300 mx-auto mb-3" />
              <p className="text-gray-500">No diary entries yet.</p>
              <p className="text-gray-400 text-sm mt-1">Add your first thought record above.</p>
            </div>
          )
          : (
            <>
              <div className="space-y-4">
                {pageEntries.map(entry => (
                  <DiaryEntryCard key={entry.id} entry={entry} onDelete={handleDelete} />
                ))}
              </div>
              <Pagination page={page} totalPages={totalPages} onPage={setPage} />
            </>
          )
      }
    </div>
  )
}
