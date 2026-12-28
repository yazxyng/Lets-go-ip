import { useState } from 'react'
import { Link } from 'react-router-dom'
import { request } from '../../api.js'
import CheckIcon from '../../components/CheckIcon.jsx'
import Logo from '../../components/Logo/Logo.jsx'
import Terms from './Terms.jsx'
import './Signup.css'

const REGIONS = ['서울', '부산', '대구', '인천', '광주', '대전', '울산', '세종', '경기', '강원', '충북', '충남', '전북',
  '전남', '경북', '경남', '제주']
const MIN_AGE = 14
const LAST_YEAR = new Date().getFullYear() - MIN_AGE
const YEARS = Array.from({ length: 80 }, (_, i) => String(LAST_YEAR - i))
const twoDigits = (count) => Array.from({ length: count }, (_, i) => String(i + 1).padStart(2, '0'))

function findErrors(form) {
  const errors = {}
  if (form.checkedLoginId !== form.loginId || !form.loginId)
    errors.loginId = '아이디 중복 확인을 해주세요.'

  if (!/^[!-~]{8,64}$/.test(form.password))
    errors.password = '비밀번호는 영어, 숫자, 특수문자로 8자 이상 써주세요.'

  if (!form.passwordConfirm || form.password !== form.passwordConfirm)
    errors.passwordConfirm = '비밀번호가 서로 달라요.'

  if (!form.name.trim())
    errors.name = '이름을 적어주세요.'

  if (!form.year || !form.month || !form.day)
    errors.birthDate = '생년월일을 골라주세요.'
  else if (isTooYoung(form))
    errors.birthDate = `만 ${MIN_AGE}세부터 가입할 수 있어요.`

  if (!form.region)
    errors.region = '거주 지역을 골라주세요.'

  if (form.checkedEmail !== form.email || !form.email)
    errors.email = '이메일 중복 확인을 해주세요.'

  if (!form.termsAgreed)
    errors.termsAgreed = '필수 약관에 동의해야 가입할 수 있어요.'

  return errors
}

function isTooYoung({ year, month, day }) {
  const today = new Date()
  return new Date(Number(year) + MIN_AGE, month - 1, day) > today
}

function Signup({ form, setForm, onNext }) {
  const [errors, setErrors] = useState({})
  const [showTerms, setShowTerms] = useState(false)

  const change = (name, value) => {
    setForm((form) => {
      const next = { ...form, [name]: value }
      // 2월 31일처럼 없는 날짜가 되면 날을 다시 고르게 한다.
      if (name === 'year' || name === 'month') {
        if (Number(next.day) > lastDay(next)) next.day = ''
      }
      return next
    })
    const errorName = ['year', 'month', 'day'].includes(name) ? 'birthDate' : name
    setErrors((errors) => ({ ...errors, [errorName]: '' }))
  }

  const checkLoginId = async () => {
    const loginId = form.loginId
    if (!/^[a-z0-9_]{4,20}$/.test(loginId)) {
      setErrors({ ...errors, loginId: '아이디는 영어 소문자, 숫자, _로 4~20자까지 쓸 수 있어요.' })
      return
    }
    await check('loginId', 'checkedLoginId', loginId, () => request('GET', `/auth/login-ids/${loginId}`),
      '이미 쓰고 있는 아이디예요. 다른 아이디를 골라주세요.')
  }

  const checkEmail = async () => {
    const email = form.email
    await check('email', 'checkedEmail', email, () => request('POST', '/auth/email-check', { email }),
      '이미 가입한 이메일이에요.')
  }

  const check = async (name, checkedName, value, send, usedMessage) => {
    try {
      const { available } = await send()
      if (available) setForm((form) => ({ ...form, [checkedName]: value }))
      setErrors((errors) => ({ ...errors, [name]: available ? '' : usedMessage }))
    } catch (e) {
      setErrors((errors) => ({ ...errors, [name]: e.message }))
    }
  }

  const submit = (event) => {
    event.preventDefault()
    const found = findErrors(form)
    setErrors(found)
    const first = Object.keys(found)[0]
    if (first) document.getElementById(`signup-${first}`)?.focus()
    else onNext()
  }

  const loginIdChecked = form.loginId !== '' && form.checkedLoginId === form.loginId
  const emailChecked = form.email !== '' && form.checkedEmail === form.email
  const passwordMatched = form.password !== '' && form.password === form.passwordConfirm

  const input = (name, props) => (
    <input id={`signup-${name}`} value={form[name]} onChange={(e) => change(name, e.target.value)}
      aria-invalid={Boolean(errors[name])} aria-describedby={`signup-${name}-message`} {...props} />
  )
  const message = (name, success) => (
    <p id={`signup-${name}-message`} className={errors[name] ? 'message error' : 'message'} aria-live="polite">
      {errors[name] || success}
    </p>
  )

  return (
    <main className="gradient-page signup">
      <Logo />
      <form onSubmit={submit} noValidate>
        <div className="form-card signup-card">
          <div className="field">
            <label className="field-label" htmlFor="signup-loginId">아이디</label>
            <div className="field-box">
              {input('loginId', { placeholder: '아이디를 입력해주세요', autoComplete: 'username', autoCapitalize: 'none' })}
              <CheckIcon on={loginIdChecked} />
              <button type="button" className="small-button on" onClick={checkLoginId}>중복 확인</button>
            </div>
            {message('loginId', loginIdChecked && '쓸 수 있는 아이디예요.')}
          </div>

          <div className="field">
            <label className="field-label" htmlFor="signup-password">비밀번호</label>
            <div className="field-box">
              {input('password', { type: 'password', placeholder: '비밀번호를 입력해주세요', autoComplete: 'new-password' })}
            </div>
            {message('password')}
          </div>

          <div className="field">
            <label className="field-label" htmlFor="signup-passwordConfirm">비밀번호 확인</label>
            <div className="field-box">
              {input('passwordConfirm', { type: 'password', placeholder: '비밀번호를 입력해주세요', autoComplete: 'new-password' })}
              <CheckIcon on={passwordMatched} />
            </div>
            {message('passwordConfirm')}
          </div>

          <hr className="signup-line" />

          <div className="field">
            <label className="field-label" htmlFor="signup-name">이름</label>
            <div className="field-box">
              {input('name', { placeholder: '이름을 입력해주세요', autoComplete: 'name', maxLength: 20 })}
            </div>
            {message('name')}
          </div>

          <fieldset className="field">
            <legend className="field-label">생년월일</legend>
            <div className="signup-birth">
              <BirthSelect id="signup-birthDate" label="태어난 해" empty="년도" options={YEARS} value={form.year}
                onChange={(value) => change('year', value)} />
              <BirthSelect label="태어난 달" empty="월" options={twoDigits(12)} value={form.month}
                onChange={(value) => change('month', value)} />
              <BirthSelect label="태어난 날" empty="일" options={twoDigits(lastDay(form))} value={form.day}
                onChange={(value) => change('day', value)} />
            </div>
            {message('birthDate')}
          </fieldset>

          <div className="field">
            <label className="field-label" htmlFor="signup-region">거주 지역</label>
            <div className="field-box signup-region">
              <select id="signup-region" className={form.region ? '' : 'empty'} value={form.region}
                onChange={(e) => change('region', e.target.value)} aria-describedby="signup-region-message">
                <option value="" disabled>거주 지역을 선택해주세요</option>
                {REGIONS.map((region) => <option key={region}>{region}</option>)}
              </select>
              <ArrowIcon />
            </div>
            {message('region')}
          </div>

          <div className="field">
            <label className="field-label" htmlFor="signup-email">이메일</label>
            <div className="field-box">
              {input('email', { type: 'email', placeholder: '이메일을 입력해주세요', autoComplete: 'email' })}
              <CheckIcon on={emailChecked} />
              <button type="button" className="small-button on" onClick={checkEmail}>중복 확인</button>
            </div>
            {message('email', emailChecked && '쓸 수 있는 이메일이에요.')}
          </div>

          <div className="signup-terms">
            <span className="signup-terms-title">필수 약관 동의</span>
            <button type="button" className="signup-terms-info" aria-label="약관 내용 보기" onClick={() => setShowTerms(true)}>
              i
            </button>
            <button type="button" className={form.termsAgreed === false ? 'small-button on' : 'small-button'}
              aria-pressed={form.termsAgreed === false} onClick={() => change('termsAgreed', false)}>
              비동의
            </button>
            <button id="signup-termsAgreed" type="button" className={form.termsAgreed ? 'small-button on' : 'small-button'}
              aria-pressed={form.termsAgreed === true} onClick={() => change('termsAgreed', true)}>
              동의
            </button>
          </div>
          {message('termsAgreed')}
        </div>
        <button className="big-button blue signup-button">회원가입하기</button>
        <div className="signup-login">
          이미 계정이 있나요? <Link to="/login">로그인하기</Link>
        </div>
      </form>
      {showTerms && <Terms onClose={() => setShowTerms(false)} />}
    </main>
  )
}

function lastDay({ year, month }) {
  return month ? new Date(Number(year) || 2000, Number(month), 0).getDate() : 31
}

function BirthSelect({ id, label, empty, options, value, onChange }) {
  return (
    <span className="signup-birth-select">
      <select id={id} aria-label={label} aria-describedby="signup-birthDate-message" value={value}
        onChange={(e) => onChange(e.target.value)}>
        <option value="" disabled>{empty}</option>
        {options.map((option) => <option key={option}>{option}</option>)}
      </select>
      <ArrowIcon />
    </span>
  )
}

function ArrowIcon() {
  return (
    <svg className="signup-arrow" viewBox="0 0 14 14" aria-hidden="true">
      <path d="M2 4.5l5 5 5-5" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

export default Signup
