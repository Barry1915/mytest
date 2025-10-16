import { useState } from 'react'
import { auth } from '../lib/api'
import { useNavigate } from 'react-router-dom'

export default function Login() {
  const nav = useNavigate()
  const [email, setEmail] = useState('demo@example.com')
  const [password, setPassword] = useState('demo1234')
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [error, setError] = useState<string | null>(null)

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    try {
      if (mode === 'login') await auth.login(email, password)
      else await auth.register(email, password, 'Learner')
      nav('/')
    } catch (e: any) {
      setError(e?.response?.data?.error ?? '网络错误')
    }
  }

  return (
    <div className="min-h-screen grid place-items-center p-6">
      <form className="card p-8 w-full max-w-md space-y-4" onSubmit={submit}>
        <h1 className="text-2xl font-bold">{mode === 'login' ? '登录' : '注册'}</h1>
        {error && <div className="text-red-600">{error}</div>}
        <input className="input" placeholder="邮箱" value={email} onChange={e => setEmail(e.target.value)} />
        <input className="input" type="password" placeholder="密码" value={password} onChange={e => setPassword(e.target.value)} />
        <div className="flex gap-3">
          <button className="btn btn-primary" type="submit">{mode === 'login' ? '登录' : '注册'}</button>
          <button className="btn" type="button" onClick={() => setMode(mode === 'login' ? 'register' : 'login')}>
            {mode === 'login' ? '没有账户? 去注册' : '已有账户? 去登录'}
          </button>
        </div>
      </form>
    </div>
  )
}
