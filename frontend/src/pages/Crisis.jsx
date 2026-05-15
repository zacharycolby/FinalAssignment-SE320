import { useState, useEffect } from 'react'
import api from '../services/api'
import { AlertTriangle, Phone, MessageSquare, Shield, Heart, Save, Loader2 } from 'lucide-react'

const EMERGENCY_RESOURCES = [
  { name: '988 Suicide & Crisis Lifeline', contact: '988', type: 'PHONE', color: 'red' },
  { name: 'Crisis Text Line', contact: 'Text HOME to 741741', type: 'TEXT', color: 'blue' },
  { name: 'Emergency Services', contact: '911', type: 'PHONE', color: 'red' },
  { name: 'NAMI Helpline', contact: '1-800-950-6264', type: 'PHONE', color: 'purple' },
  { name: 'SAMHSA Helpline', contact: '1-800-662-4357', type: 'PHONE', color: 'green' },
]

export default function Crisis() {
  const [tab, setTab] = useState('resources')
  const [strategies, setStrategies] = useState([])
  const [safetyPlan, setSafetyPlan] = useState({
    warningSigns: '', internalCopingStrategies: '',
    socialContacts: '', professionalContacts: '', safeEnvironment: ''
  })
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)
  const [crisisText, setCrisisText] = useState('')
  const [crisisResult, setCrisisResult] = useState(null)
  const [detecting, setDetecting] = useState(false)

  useEffect(() => {
    api.get('/api/crisis/coping-strategies').then(r => setStrategies(r.data)).catch(console.error)
    api.get('/api/crisis/safety-plan').then(r => {
      if (r.data && r.data.id) setSafetyPlan(r.data)
    }).catch(console.error)
  }, [])

  const saveSafetyPlan = async () => {
    setSaving(true)
    try {
      await api.put('/api/crisis/safety-plan', safetyPlan)
      setSaved(true)
      setTimeout(() => setSaved(false), 3000)
    } catch (err) {
      alert('Error saving safety plan')
    } finally {
      setSaving(false)
    }
  }

  const detectCrisis = async () => {
    if (!crisisText.trim()) return
    setDetecting(true)
    try {
      const res = await api.post('/api/crisis/detect', { text: crisisText })
      setCrisisResult(res.data)
    } catch (err) {
      alert('Error running crisis detection')
    } finally {
      setDetecting(false)
    }
  }

  const riskColors = { LOW: 'green', MEDIUM: 'yellow', HIGH: 'orange', CRITICAL: 'red', UNKNOWN: 'gray' }

  const tabs = [
    { id: 'resources', label: 'Crisis Resources', icon: Phone },
    { id: 'coping', label: 'Coping Strategies', icon: Heart },
    { id: 'safety', label: 'Safety Plan', icon: Shield },
    { id: 'detect', label: 'Risk Check', icon: AlertTriangle },
  ]

  return (
    <div className="p-8 max-w-4xl mx-auto">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-gray-900">Crisis Support</h1>
        <p className="text-gray-500 mt-1">Resources, strategies, and your personal safety plan</p>
      </div>

      {/* Emergency banner */}
      <div className="bg-red-50 border border-red-200 rounded-2xl p-4 mb-6 flex items-center gap-3">
        <AlertTriangle className="w-5 h-5 text-red-600 flex-shrink-0" />
        <p className="text-sm text-red-800">
          <strong>If you are in immediate danger, call 911.</strong>{' '}
          For a mental health crisis, call or text <strong>988</strong>.
        </p>
      </div>

      {/* Tabs */}
      <div className="flex gap-1 bg-gray-100 p-1 rounded-xl mb-6 flex-wrap">
        {tabs.map(({ id, label, icon: Icon }) => (
          <button key={id} onClick={() => setTab(id)}
            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition-colors
              ${tab === id ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-500 hover:text-gray-700'}`}>
            <Icon className="w-4 h-4" />
            {label}
          </button>
        ))}
      </div>

      {/* Crisis Resources */}
      {tab === 'resources' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {EMERGENCY_RESOURCES.map(r => (
            <div key={r.name} className="card flex items-center gap-4">
              <div className={`w-10 h-10 bg-${r.color}-100 rounded-xl flex items-center justify-center flex-shrink-0`}>
                {r.type === 'TEXT'
                  ? <MessageSquare className={`w-5 h-5 text-${r.color}-600`} />
                  : <Phone className={`w-5 h-5 text-${r.color}-600`} />}
              </div>
              <div>
                <p className="font-medium text-gray-900 text-sm">{r.name}</p>
                <p className={`text-sm font-bold text-${r.color}-600`}>{r.contact}</p>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Coping Strategies */}
      {tab === 'coping' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {strategies.map(s => (
            <div key={s.id} className="card">
              <span className="text-xs font-medium text-blue-600 bg-blue-50 px-2.5 py-1 rounded-full">
                {s.category}
              </span>
              <h3 className="font-semibold text-gray-900 mt-3 mb-1">{s.title}</h3>
              <p className="text-sm text-gray-600">{s.description}</p>
            </div>
          ))}
        </div>
      )}

      {/* Safety Plan */}
      {tab === 'safety' && (
        <div className="card">
          <h2 className="font-semibold text-gray-900 mb-6">My Personal Safety Plan</h2>
          <div className="space-y-5">
            {[
              { key: 'warningSigns', label: 'Warning Signs', placeholder: 'Signs that a crisis may be developing (thoughts, feelings, behaviors)...' },
              { key: 'internalCopingStrategies', label: 'Internal Coping Strategies', placeholder: 'Things I can do on my own to distract or calm myself...' },
              { key: 'socialContacts', label: 'People & Social Settings', placeholder: 'People I can contact or places I can go for distraction...' },
              { key: 'professionalContacts', label: 'Professional Contacts', placeholder: 'Therapist, doctor, or crisis line numbers...' },
              { key: 'safeEnvironment', label: 'Making the Environment Safe', placeholder: 'Steps to make my environment safer during a crisis...' },
            ].map(({ key, label, placeholder }) => (
              <div key={key}>
                <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
                <textarea className="textarea" rows={3} placeholder={placeholder}
                  value={safetyPlan[key] || ''}
                  onChange={e => setSafetyPlan(p => ({ ...p, [key]: e.target.value }))} />
              </div>
            ))}

            <button onClick={saveSafetyPlan} disabled={saving}
              className="btn-primary flex items-center gap-2 disabled:opacity-50">
              {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
              {saving ? 'Saving...' : saved ? '✓ Saved!' : 'Save Safety Plan'}
            </button>
          </div>
        </div>
      )}

      {/* Risk Check */}
      {tab === 'detect' && (
        <div className="space-y-4">
          <div className="card">
            <h2 className="font-semibold text-gray-900 mb-2">Check Your Text for Risk Indicators</h2>
            <p className="text-sm text-gray-500 mb-4">
              Paste or type something you&apos;ve written to get an AI assessment of crisis indicators.
            </p>
            <textarea className="textarea mb-4" rows={5}
              placeholder="Type or paste text here to analyze..."
              value={crisisText} onChange={e => setCrisisText(e.target.value)} />
            <button onClick={detectCrisis} disabled={detecting || !crisisText.trim()}
              className="btn-primary flex items-center gap-2 disabled:opacity-50">
              {detecting ? <Loader2 className="w-4 h-4 animate-spin" /> : <AlertTriangle className="w-4 h-4" />}
              {detecting ? 'Analyzing...' : 'Run Risk Check'}
            </button>
          </div>

          {crisisResult && (
            <div className={`card border-${riskColors[crisisResult.riskLevel] || 'gray'}-200 bg-${riskColors[crisisResult.riskLevel] || 'gray'}-50`}>
              <div className="flex items-center gap-3 mb-4">
                <span className={`text-lg font-bold text-${riskColors[crisisResult.riskLevel] || 'gray'}-700`}>
                  Risk Level: {crisisResult.riskLevel}
                </span>
                {crisisResult.requiresImmediate && (
                  <span className="bg-red-600 text-white text-xs px-2 py-1 rounded-full font-medium">
                    Immediate Action Required
                  </span>
                )}
              </div>
              <p className="text-sm text-gray-700 mb-3"><strong>Recommendation:</strong> {crisisResult.recommendedAction}</p>
              {crisisResult.indicators?.length > 0 && (
                <div>
                  <p className="text-sm font-medium text-gray-700 mb-2">Indicators found:</p>
                  <ul className="space-y-1">
                    {crisisResult.indicators.map((ind, i) => (
                      <li key={i} className="text-sm text-gray-600 flex gap-2">
                        <span className="text-orange-500">•</span> {ind}
                      </li>
                    ))}
                  </ul>
                </div>
              )}
              {crisisResult.requiresImmediate && (
                <div className="mt-4 bg-red-100 rounded-xl p-3">
                  <p className="text-sm font-bold text-red-800">Please reach out immediately:</p>
                  <p className="text-sm text-red-700">Call or text <strong>988</strong> · Emergency: <strong>911</strong></p>
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  )
}
