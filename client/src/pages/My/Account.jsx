import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { removeToken, request } from '../../api.js'

function Account() {
  const navigate = useNavigate()
  const [withdrawing, setWithdrawing] = useState(false)

  const leave = () => {
    removeToken()
    navigate('/', { replace: true })
  }

  const logout = async () => {
    // 서버에 닿지 않아도 이 기기에서는 로그아웃한다.
    await request('POST', '/auth/logout').catch(() => {})
    leave()
  }

  return (
    <div className="my-account">
      <button type="button" onClick={logout}>로그아웃</button>
      <button type="button" onClick={() => setWithdrawing(true)}>회원 탈퇴</button>
      {withdrawing && <Withdrawal onClose={() => setWithdrawing(false)} onDone={leave} />}
    </div>
  )
}

function Withdrawal({ onClose, onDone }) {
  const dialog = useRef(null)
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  useEffect(() => {
    dialog.current.showModal()
  }, [])

  const submit = async (event) => {
    event.preventDefault()
    if (!password) {
      setError('비밀번호를 적어주세요.')
      return
    }
    setSending(true)
    try {
      await request('POST', '/users/me/withdrawal', { password })
      onDone()
    } catch (e) {
      setError(e.message)
      setSending(false)
    }
  }

  return (
    <dialog ref={dialog} className="my-withdrawal" aria-labelledby="my-withdrawal-title" onClose={onClose}>
      <form onSubmit={submit} noValidate>
        <h2 id="my-withdrawal-title">정말 탈퇴할까요?</h2>
        <p>내 정보와 사진, 면접 답변, 완료한 카드, 메모, 성적이 바로 지워지고 되돌릴 수 없어요.</p>
        <div className="field">
          <label className="field-label" htmlFor="my-withdrawal-password">비밀번호</label>
          <div className="field-box">
            <input id="my-withdrawal-password" type="password" autoComplete="current-password" value={password}
              onChange={(e) => { setPassword(e.target.value); setError('') }} />
          </div>
          <p className="message error" role="alert">{error}</p>
        </div>
        <button type="button" className="big-button yellow" onClick={() => dialog.current.close()}>계속 쓸래요</button>
        <button className="my-withdrawal-button" disabled={sending}>{sending ? '탈퇴하고 있어요' : '탈퇴하기'}</button>
      </form>
    </dialog>
  )
}

export default Account
