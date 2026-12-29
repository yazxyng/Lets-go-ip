import { useNavigate, useOutletContext } from 'react-router-dom'
import { removeToken, request } from '../../api.js'
import '../../styles/card.css'
import './Soon.css'

/** 디자인이 나오기 전까지 보여주는 임시 화면. 마이에는 로그아웃만 있다. */
function Soon({ title, canLogout = false }) {
  const navigate = useNavigate()
  const { user } = useOutletContext()

  const logout = async () => {
    // 서버에 닿지 않아도 이 기기에서는 로그아웃한다.
    await request('POST', '/auth/logout').catch(() => {})
    removeToken()
    navigate('/', { replace: true })
  }

  return (
    <section className="card outlined soon">
      <h1>{title}</h1>
      {canLogout && user && <p>{user.name ?? user.loginId}님, 반가워요!</p>}
      <p>이 화면은 준비하고 있어요.</p>
      {canLogout && <button type="button" className="pill" onClick={logout}>로그아웃</button>}
    </section>
  )
}

export default Soon
