import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { review } from '../lib/api'
import { useState } from 'react'

export default function Review() {
  const qc = useQueryClient()
  const [currentIdx, setCurrentIdx] = useState(0)
  const { data } = useQuery({ queryKey: ['queue'], queryFn: () => review.queue(0, 20) })
  const items = data?.content ?? []
  const current = items[currentIdx]

  const { mutate } = useMutation({
    mutationFn: ({ wordId, q }: { wordId: number; q: number }) => review.grade(wordId, q),
    onSuccess: () => {
      if (currentIdx + 1 < items.length) setCurrentIdx(currentIdx + 1)
      else qc.invalidateQueries({ queryKey: ['queue'] })
    }
  })

  if (!current) return (
    <div className="min-h-screen grid place-items-center p-6">
      <div className="card p-8">暂无待复习的卡片</div>
    </div>
  )

  const w = current.word

  return (
    <div className="min-h-screen grid place-items-center p-6">
      <div className="card p-8 w-full max-w-xl space-y-4">
        <div className="text-2xl font-bold">{w.lemma}</div>
        {w.phonetic && <div className="text-slate-500">{w.phonetic}</div>}
        <div className="mt-4 text-slate-700">{w.meaning}</div>
        {w.example && <div className="text-slate-500 text-sm">例句：{w.example}</div>}
        <div className="grid grid-cols-3 gap-3 pt-4">
          {[0,1,2,3,4,5].map(q => (
            <button key={q} className="btn" onClick={() => mutate({ wordId: w.id, q })}>{q}</button>
          ))}
        </div>
      </div>
    </div>
  )
}
