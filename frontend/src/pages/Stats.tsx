import { useQuery } from '@tanstack/react-query'
import { api } from '../lib/api'
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts'

export default function Stats() {
  const { data: daily } = useQuery({ queryKey: ['daily'], queryFn: async () => {
    const { data } = await api.get('/api/stats/daily', { params: { days: 14 } })
    return Object.entries<number>(data).map(([date, count]) => ({ date, count }))
  }})

  return (
    <div className="min-h-screen p-6">
      <h1 className="text-2xl font-bold mb-4">学习统计</h1>
      <div className="card p-6">
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={daily ?? []}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="date" hide={false} tick={{ fontSize: 12 }} />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Line type="monotone" dataKey="count" stroke="#6366f1" strokeWidth={2} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  )
}
