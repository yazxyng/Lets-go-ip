import { useEffect, useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { getToken, removeToken, request } from '../../api.js'
import Logo from '../../components/Logo/Logo.jsx'
import './Home.css'

/** 홈 디자인이 나오기 전까지 로그인됐는지 확인하는 임시 화면 */
function Home() {
  const navigate = useNavigate()
  const [message, setMessage] = useState('불러오고 있어요.')

  useEffect(() => {
    if (!getToken()) return
    request('GET', '/users/me')
      .then((user) => setMessage(`${user.name ?? user.loginId}님, 반가워요!`))
      .catch((e) => {
        if (e.status === 401) {
          removeToken()
          navigate('/', { replace: true })
        } else {
          setMessage(e.message)
        }
      })
  }, [navigate])

  if (!getToken()) return <Navigate to="/" replace />

  const logout = async () => {
    // 서버에 닿지 않아도 이 기기에서는 로그아웃한다.
    await request('POST', '/auth/logout').catch(() => {})
    removeToken()
    navigate('/', { replace: true })
  }

  return (
    <main className="gradient-page home">
      <Logo />
      <p className="home-message">{message}</p>
      <button type="button" className="big-button yellow" onClick={logout}>로그아웃</button>
    </main>
  )
}

export default Home
