import { useCallback, useEffect, useState } from 'react'
import { Link, Navigate, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { getToken, removeToken, request } from '../../api.js'
import { dDay } from '../../date.js'
import { useNotes } from '../../useNotes.js'
import logo from '../../img/lets-go-ip-logo.png'
import Icon from '../Icon/Icon.jsx'
import './AppLayout.css'

const MENUS = [
  { path: '/home', icon: 'home', label: '홈' },
  { path: '/search', icon: 'search', label: '검색' },
  { path: '/plan', icon: 'plan', label: '플랜' },
  { path: '/prepare', icon: 'prepare', label: '준비' },
  { path: '/my', icon: 'my', label: '마이' },
]

/** 로그인한 뒤의 화면이 같이 쓰는 위쪽 바와 아래 메뉴. 화면에서는 useOutletContext()로 user, setUser, photo, setPhoto, notify, onError와 useNotes의 값을 쓴다. */
function AppLayout() {
  const navigate = useNavigate()
  const [user, setUser] = useState(null)
  const [photo, setPhoto] = useState(null)
  const [notice, setNotice] = useState(null)

  /** 메뉴 위에 잠깐 나왔다 사라지는 안내 */
  const notify = useCallback((message) => setNotice({ message }), [])
  const onError = useCallback((error) => {
    if (error.status === 401) {
      removeToken()
      navigate('/', { replace: true })
    } else {
      notify(error.message)
    }
  }, [navigate, notify])

  const noteContext = useNotes(onError)

  useEffect(() => {
    if (!getToken()) return
    request('GET', '/users/me').then(setUser).catch(onError)
    // 사진을 못 불러와도 아이콘이 나오므로 따로 안내하지 않는다.
    request('GET', '/users/me/photo').then(({ image }) => setPhoto(image)).catch(() => {})
  }, [onError])

  useEffect(() => {
    if (!notice) return undefined
    const timer = setTimeout(() => setNotice(null), 2500)
    return () => clearTimeout(timer)
  }, [notice])

  if (!getToken()) return <Navigate to="/" replace />

  return (
    <div className="app">
      <header className="app-header">
        <Link to="/home"><img src={logo} alt="렛츠 GO!입 홈" width="54" height="32" /></Link>
        {user && <span className="app-dday" title="목표 학교 원서 마감일까지">{dDay(user.deadline)}</span>}
        <button type="button" aria-label="알림" onClick={() => notify('알림은 준비하고 있어요.')}>
          <Icon name="bell" size={32} />
        </button>
      </header>

      <main className="app-main">
        <Outlet context={{ user, setUser, photo, setPhoto, notify, onError, ...noteContext }} />
      </main>

      <div className="app-bottom">
        <p className="app-notice" role="status">{notice?.message}</p>
        <nav className="app-nav" aria-label="메뉴">
          {MENUS.map(({ path, icon, label }) => (
            <NavLink key={path} to={path}><Icon name={icon} size={26} />{label}</NavLink>
          ))}
        </nav>
      </div>
    </div>
  )
}

export default AppLayout
