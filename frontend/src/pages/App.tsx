import { Link, useNavigate } from 'react-router-dom'
import { useEffect } from 'react'

export default function App() {
  const nav = useNavigate()
  useEffect(() => {
    if (!localStorage.getItem('token')) {
      nav('/login')
    }
  }, [])

  return (
    <div className="min-h-screen p-6">
      <header className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">词海 Vocab</h1>
        <nav className="flex gap-4">
          <Link className="btn btn-primary" to="/review">开始复习</Link>
          <Link className="btn" to="/words">单词库</Link>
          <Link className="btn" to="/stats">统计</Link>
        </nav>
      </header>
      <div className="grid gap-6 md:grid-cols-2">
        <section className="card p-6">
          <h2 className="font-semibold mb-2">今日目标</h2>
          <p className="text-slate-600">完成 20 张卡片，保持连续学习</p>
        </section>
        <section className="card p-6">
          <h2 className="font-semibold mb-2">统计</h2>
          <p className="text-slate-600">连续打卡 0 天，待做卡片 0</p>
        </section>
      </div>
    </div>
  )
}
