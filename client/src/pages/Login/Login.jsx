import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { request, saveToken } from '../../api.js'
import Logo from '../../components/Logo/Logo.jsx'
import './Login.css'
import { Link } from 'react-router-dom'

function Login() {
  const navigate = useNavigate()
  const [loginId, setLoginId] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  const login = async (event) => {
    event.preventDefault()
    if (!loginId.trim() || !password) {
      setError(loginId.trim() ? '비밀번호를 적어주세요.' : '아이디를 적어주세요.')
      return
    }
    setSending(true)
    setError('')
    try {
      const { token } = await request('POST', '/auth/login', { loginId, password })
      saveToken(token)
      navigate('/home', { replace: true })
    } catch (e) {
      setError(e.message)
      setSending(false)
    }
  }

  return (
    <main className="gradient-page login">
      <Logo />
      <form className="login-form" onSubmit={login} noValidate>
        <input className="login-input" aria-label="아이디" placeholder="아이디를 입력해주세요" autoComplete="username"
          autoCapitalize="none" value={loginId} onChange={(e) => setLoginId(e.target.value)} />
        <input className="login-input" type="password" aria-label="비밀번호" placeholder="비밀번호를 입력해주세요"
          autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <p className="message error login-error" role="alert">{error}</p>
        <button className="big-button yellow login-button" disabled={sending}>
          {sending ? '로그인하고 있어요' : '로그인하기'}
        </button>
        <div className="signup-login">
          계정이 없나요? <Link to="/signup">회원가입하기</Link>
        </div>
      </form>
    </main>
  )
}

export default Login
