import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Logo from '../../components/Logo/Logo.jsx'
import './RecoveryCode.css'

/** 복구 코드는 서버에도 원래 값이 없어서 지금 한 번만 보여줄 수 있다. */
function RecoveryCode({ code }) {
  const navigate = useNavigate()
  const [saved, setSaved] = useState(false)
  const [message, setMessage] = useState('')

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(code)
      setMessage('복사했어요. 메모장에 붙여넣어 두세요.')
    } catch {
      setMessage('복사하지 못했어요. 화면을 캡처해 주세요.')
    }
  }

  return (
    <main className="gradient-page recovery">
      <Logo />
      <div className="form-card recovery-card">
        <h1>복구 코드를 꼭 저장해 주세요</h1>
        <p>비밀번호를 잊었을 때 필요해요. 이 화면을 나가면 다시 볼 수 없어요.</p>
        <strong className="recovery-code">{code}</strong>
        <button type="button" className="small-button on recovery-copy" onClick={copy}>복사하기</button>
        <p className="message" aria-live="polite">{message}</p>
        <label className="recovery-saved">
          <input type="checkbox" checked={saved} onChange={(e) => { setSaved(e.target.checked); setMessage('') }} />
          캡처하거나 적어뒀어요
        </label>
      </div>
      <button type="button" className="big-button blue recovery-button"
        onClick={() => (saved ? navigate('/home', { replace: true }) : setMessage('저장한 뒤에 위의 칸을 눌러주세요.'))}>
        시작하기
      </button>
    </main>
  )
}

export default RecoveryCode
