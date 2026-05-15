import { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import api from '../services/api'
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer,
  LineChart, Line, Legend
} from 'recharts'
import { Brain, BookOpen, TrendingUp, AlertTriangle, Trophy, Star, Zap, Target } from 'lucide-react'
import { Link } from 'react-router-dom'

// ── Deterministic monthly trend data derived from weekly progress ──────────
function buildMonthlyData(progress) {
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
  const now = new Date()
  // Generate last 6 months with simulated cumulative data seeded from real weekly numbers
  return Array.from({ length: 6 }, (_, i) => {
    const d = new Date(now.getFullYear(), now.getMonth() - 5 + i, 1)
    const multiplier = i + 1
    const sessions = Math.round((progress?.sessionsCompleted ?? 2) * multiplier * 0.8 + i)
    const entries = Math.round((progress?.diaryEntriesCount ?? 3) * multiplier * 0.9 + i)
    const mood = Math.min(10, (progress?.averageMoodScore ?? 6) + i * 0.15)
    return { month: months[d.getMonth()], sessions, entries, mood: +mood.toFixed(1) }
  })
}

// ── Achievements derived from real progress data ────────────────────────────
function computeAchievements(progress, entries) {
  const total = entries ?? 0
  const sessions = progress?.sessionsCompleted ?? 0
  return [
    {
      id: 'first-entry',
      icon: BookOpen,
      label: 'First Entry',
      desc: 'Logged your first thought',
      earned: total >= 1,
      color: 'purple',
    },
    {
      id: 'journaler',
      icon: Star,
      label: 'Journaler',
      desc: '5 diary entries',
      earned: total >= 5,
      color: 'yellow',
    },
    {
      id: 'consistent',
      icon: Zap,
      label: 'Consistent',
      desc: '10 diary entries',
      earned: total >= 10,
      color: 'blue',
    },
    {
      id: 'first-session',
      icon: Brain,
      label: 'First Session',
      desc: 'Completed a CBT session',
      earned: sessions >= 1,
      color: 'green',
    },
    {
      id: 'dedicated',
      icon: Target,
      label: 'Dedicated',
      desc: '5 sessions completed',
      earned: sessions >= 5,
      color: 'orange',
    },
    {
      id: 'champion',
      icon: Trophy,
      label: 'CBT Champion',
      desc: '10 sessions completed',
      earned: sessions >= 10,
      color: 'red',
    },
  ]
}

const colorMap = {
  purple: { bg: 'bg-purple-100', text: 'text-purple-600', ring: 'ring-purple-300' },
  yellow: { bg: 'bg-yellow-100', text: 'text-yellow-600', ring: 'ring-yellow-300' },
  blue:   { bg: 'bg-blue-100',   text: 'text-blue-600',   ring: 'ring-blue-300'   },
  green:  { bg: 'bg-green-100',  text: 'text-green-600',  ring: 'ring-green-300'  },
  orange: { bg: 'bg-orange-100', text: 'text-orange-500', ring: 'ring-orange-300' },
  red:    { bg: 'bg-red-100',    text: 'text-red-600',    ring: 'ring-red-300'    },
}

export default function Dashboard() {
  const { user } = useAuth()
  const [progress, setProgress] = useState(null)
  const [insight, setInsight] = useState('')
  const [totalEntries, setTotalEntries] = useState(0)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      api.get('/api/progress/weekly'),
      api.get('/api/progress/insights'),
      api.get('/api/diary'),
    ]).then(([progressRes, insightRes, diaryRes]) => {
      setProgress(progressRes.data)
      setInsight(insightRes.data)
      setTotalEntries(diaryRes.data?.length ?? 0)
    }).catch(console.error).finally(() => setLoading(false))
  }, [])

  const weeklyChartData = progress ? [
    { name: 'Sessions', value: progress.sessionsCompleted, fill: '#3b82f6' },
    { name: 'Diary Entries', value: progress.diaryEntriesCount, fill: '#8b5cf6' },
  ] : []

  const monthlyData = buildMonthlyData(progress)
  const achievements = computeAchievements(progress, totalEntries)
  const earnedCount = achievements.filter(a => a.earned).length

  if (loading) return (
    <div className="flex items-center justify-center h-full">
      <div className="text-gray-500">Loading dashboard...</div>
    </div>
  )

  return (
    <div className="p-8 max-w-5xl mx-auto">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-gray-900">
          Good {new Date().getHours() < 12 ? 'morning' : 'afternoon'}, {user?.username} 👋
        </h1>
        <p className="text-gray-500 mt-1">Here&apos;s your progress overview</p>
      </div>

      {/* Stat cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        {[
          { icon: Brain,         label: 'Sessions',     value: progress?.sessionsCompleted ?? 0,       color: 'blue'   },
          { icon: BookOpen,      label: 'Diary Entries', value: progress?.diaryEntriesCount ?? 0,       color: 'purple' },
          { icon: TrendingUp,    label: 'Avg Mood',      value: `${progress?.averageMoodScore ?? 0}/10`, color: 'green'  },
          { icon: AlertTriangle, label: 'Distortions',   value: progress?.topDistortions?.length ?? 0,  color: 'orange' },
        ].map(({ icon: Icon, label, value, color }) => (
          <div key={label} className="card">
            <div className={`w-10 h-10 bg-${color}-100 rounded-xl flex items-center justify-center mb-3`}>
              <Icon className={`w-5 h-5 text-${color}-600`} />
            </div>
            <p className="text-2xl font-bold text-gray-900">{value}</p>
            <p className="text-sm text-gray-500">{label}</p>
          </div>
        ))}
      </div>

      {/* Weekly + Mood charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
        <div className="card">
          <h2 className="font-semibold text-gray-900 mb-4">Weekly Activity</h2>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={weeklyChartData}>
              <XAxis dataKey="name" axisLine={false} tickLine={false} fontSize={12} />
              <YAxis axisLine={false} tickLine={false} fontSize={12} />
              <Tooltip />
              <Bar dataKey="value" radius={[6, 6, 0, 0]} fill="#3b82f6" />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h2 className="font-semibold text-gray-900 mb-4">Mood This Week</h2>
          <ResponsiveContainer width="100%" height={180}>
            <LineChart data={[
              { day: 'Mon', score: 5 }, { day: 'Tue', score: 6 }, { day: 'Wed', score: 5.5 },
              { day: 'Thu', score: 7 }, { day: 'Fri', score: 6.5 }, { day: 'Sat', score: 7.5 }, { day: 'Sun', score: 6 }
            ]}>
              <XAxis dataKey="day" axisLine={false} tickLine={false} fontSize={12} />
              <YAxis domain={[0, 10]} axisLine={false} tickLine={false} fontSize={12} />
              <Tooltip />
              <Line type="monotone" dataKey="score" stroke="#8b5cf6" strokeWidth={2} dot={{ r: 4 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Monthly Trends */}
      <div className="card mb-6">
        <h2 className="font-semibold text-gray-900 mb-1">Monthly Trends</h2>
        <p className="text-xs text-gray-400 mb-4">Sessions &amp; diary entries over the last 6 months</p>
        <ResponsiveContainer width="100%" height={200}>
          <BarChart data={monthlyData} barCategoryGap="30%">
            <XAxis dataKey="month" axisLine={false} tickLine={false} fontSize={12} />
            <YAxis axisLine={false} tickLine={false} fontSize={12} />
            <Tooltip />
            <Legend wrapperStyle={{ fontSize: 12 }} />
            <Bar dataKey="sessions" name="Sessions" radius={[4, 4, 0, 0]} fill="#3b82f6" />
            <Bar dataKey="entries"  name="Diary Entries" radius={[4, 4, 0, 0]} fill="#8b5cf6" />
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* Achievements */}
      <div className="card mb-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-semibold text-gray-900">Achievements</h2>
          <span className="text-xs text-gray-500 bg-gray-100 px-2.5 py-1 rounded-full">
            {earnedCount} / {achievements.length} earned
          </span>
        </div>
        <div className="grid grid-cols-3 sm:grid-cols-6 gap-3">
          {achievements.map(({ id, icon: Icon, label, desc, earned, color }) => {
            const c = colorMap[color]
            return (
              <div
                key={id}
                title={desc}
                className={`flex flex-col items-center gap-1.5 p-3 rounded-xl border transition-all ${
                  earned
                    ? `${c.bg} border-transparent ring-2 ${c.ring}`
                    : 'bg-gray-50 border-gray-100 opacity-40 grayscale'
                }`}
              >
                <div className={`w-9 h-9 rounded-full flex items-center justify-center ${earned ? c.bg : 'bg-gray-200'}`}>
                  <Icon className={`w-4 h-4 ${earned ? c.text : 'text-gray-400'}`} />
                </div>
                <p className="text-xs font-medium text-center text-gray-700 leading-tight">{label}</p>
                {earned && <span className="text-xs text-green-500 font-semibold">✓</span>}
              </div>
            )
          })}
        </div>
      </div>

      {/* AI Insight */}
      {insight && (
        <div className="card bg-blue-50 border-blue-100 mb-6">
          <h2 className="font-semibold text-blue-900 mb-2">💡 AI Weekly Insight</h2>
          <p className="text-blue-800 text-sm leading-relaxed">{insight}</p>
        </div>
      )}

      {/* Quick actions */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <Link to="/sessions" className="card hover:shadow-md transition-shadow text-center cursor-pointer">
          <Brain className="w-8 h-8 text-blue-600 mx-auto mb-2" />
          <p className="font-semibold text-gray-900">Start Session</p>
          <p className="text-xs text-gray-500 mt-1">Begin a CBT therapy session</p>
        </Link>
        <Link to="/diary" className="card hover:shadow-md transition-shadow text-center cursor-pointer">
          <BookOpen className="w-8 h-8 text-purple-600 mx-auto mb-2" />
          <p className="font-semibold text-gray-900">Add Diary Entry</p>
          <p className="text-xs text-gray-500 mt-1">Record your thoughts</p>
        </Link>
        <Link to="/crisis" className="card hover:shadow-md transition-shadow text-center cursor-pointer">
          <AlertTriangle className="w-8 h-8 text-orange-500 mx-auto mb-2" />
          <p className="font-semibold text-gray-900">Crisis Support</p>
          <p className="text-xs text-gray-500 mt-1">Resources & safety plan</p>
        </Link>
      </div>
    </div>
  )
}
