import { useState } from 'react'
import Terms from './Terms.jsx'
import './TermsAgree.css'

/** 필수 약관 동의 한 줄. agreed는 아직 고르지 않았으면 null */
function TermsAgree({ id, agreed, onChange }) {
  const [showTerms, setShowTerms] = useState(false)

  return (
    <div className="terms-agree">
      <span className="terms-agree-title">필수 약관 동의</span>
      <button type="button" className="terms-agree-info" aria-label="약관 내용 보기" onClick={() => setShowTerms(true)}>i</button>
      <button type="button" className={agreed === false ? 'small-button on' : 'small-button'} aria-pressed={agreed === false}
        onClick={() => onChange(false)}>
        비동의
      </button>
      <button id={id} type="button" className={agreed ? 'small-button on' : 'small-button'} aria-pressed={agreed === true}
        onClick={() => onChange(true)}>
        동의
      </button>
      {showTerms && <Terms onClose={() => setShowTerms(false)} />}
    </div>
  )
}

export default TermsAgree
