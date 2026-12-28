import { useState } from 'react'
import { Link } from 'react-router-dom'
import Logo from '../../components/Logo/Logo.jsx'
import './Start.css'

const SOCIALS = [
  { id: 'google', name: '구글' },
  { id: 'kakao', name: '카카오' },
  { id: 'naver', name: '네이버' },
]

function Start() {
  const [message, setMessage] = useState('')

  return (
    <main className="gradient-page start">
      <Logo />
      <div className="start-buttons">
        <Link className="big-button yellow" to="/login">로그인하기</Link>
        <Link className="big-button blue" to="/signup">회원가입하기</Link>
      </div>
      <hr className="start-line" />
      <div className="start-socials">
        {SOCIALS.map(({ id, name }) => (
          <button key={id} type="button" className={`start-social ${id}`} aria-label={`${name}로 로그인`}
            onClick={() => setMessage(`${name} 로그인은 준비하고 있어요.`)} />
        ))}
      </div>
      <p className="start-message" aria-live="polite">{message}</p>
    </main>
  )
}

export default Start
