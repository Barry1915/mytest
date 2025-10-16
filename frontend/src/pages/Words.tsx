import { useQuery } from '@tanstack/react-query'
import { words } from '../lib/api'

export default function Words() {
  const { data } = useQuery({ queryKey: ['words'], queryFn: () => words.search({}) })

  return (
    <div className="min-h-screen p-6 space-y-6">
      <h1 className="text-2xl font-bold">单词库</h1>
      <div className="grid gap-4 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4">
        {data?.content?.map((w: any) => (
          <div key={w.id} className="card p-4">
            <div className="flex items-start justify-between">
              <div>
                <div className="text-lg font-semibold">{w.lemma}</div>
                <div className="text-slate-500 text-sm">{w.phonetic}</div>
              </div>
              <button className="btn btn-primary" onClick={() => words.addToQueue(w.id)}>加入复习</button>
            </div>
            <div className="mt-2 text-slate-700 text-sm">{w.meaning}</div>
            {w.example && <div className="mt-2 text-slate-500 text-sm">例句：{w.example}</div>}
          </div>
        ))}
      </div>
    </div>
  )
}
