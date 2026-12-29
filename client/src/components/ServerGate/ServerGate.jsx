import { useEffect, useState } from 'react'
import { checkServer, getToken } from '../../api.js'
import Logo from '../Logo/Logo.jsx'
import './ServerGate.css'

const SHOW_TEXT_AFTER = 1000
const RETRY_AFTER = 3000
const LONG_WAIT = 120000

// 개발할 때 주소 끝에 ?loading을 붙이면 로딩 화면이 계속 보인다.
const previewing = import.meta.env.DEV && window.location.search === '?loading'

/** 처음 들어왔을 때 서버가 켜질 때까지 로딩 화면을 보여준다. 켜져 있으면 바로 지나간다. */
function ServerGate({ children }) {
  const [ready, setReady] = useState(false)
  const [waiting, setWaiting] = useState(previewing)
  const [long, setLong] = useState(false)

  useEffect(() => {
    if (previewing) return undefined
    let stopped = false
    let retryTimer
    let waited = false
    const check = async () => {
      const ok = await checkServer()
      if (stopped) return
      // 개발할 때는 백엔드가 꺼져 있어도 화면을 고칠 수 있게 지나간다.
      if (ok || import.meta.env.DEV) {
        // 로딩 화면을 봤다면 시작 화면으로 보낸다. 로그인한 사람은 보던 화면으로 간다.
        if (waited && !getToken()) window.history.replaceState(null, '', '/')
        setReady(true)
      } else {
        retryTimer = setTimeout(check, RETRY_AFTER)
      }
    }
    check()
    const textTimer = setTimeout(() => {
      waited = true
      setWaiting(true)
    }, SHOW_TEXT_AFTER)
    const longTimer = setTimeout(() => setLong(true), LONG_WAIT)
    return () => {
      stopped = true
      clearTimeout(retryTimer)
      clearTimeout(textTimer)
      clearTimeout(longTimer)
    }
  }, [])

  if (ready) return children

  return (
    <main className="gradient-page server-gate">
      <Logo />
      <div className="server-gate-text" role="status">
        {waiting && (
          <>
            <span className="server-gate-spinner" aria-hidden="true" />
            <strong>서버 준비 중이에요</strong>
            <p>{long ? '조금 오래 걸리고 있어요. 인터넷 연결도 확인해 주세요.' : '1분쯤 걸릴 수 있어요. 준비되면 바로 넘어가요!'}</p>
          </>
        )}
      </div>
    </main>
  )
}

export default ServerGate
