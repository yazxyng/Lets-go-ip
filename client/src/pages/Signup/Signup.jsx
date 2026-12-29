import { useState } from 'react'
import { Link } from 'react-router-dom'
import { request } from '../../api.js'
import BirthSelect from '../../components/BirthSelect/BirthSelect.jsx'
import CheckIcon from '../../components/CheckIcon.jsx'
import Logo from '../../components/Logo/Logo.jsx'
import RegionSelect from '../../components/RegionSelect/RegionSelect.jsx'
import TermsAgree from '../../components/TermsAgree/TermsAgree.jsx'
import { changeBirth, isTooYoung, MIN_AGE } from '../../date.js'
import './Signup.css'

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

function Signup({ form, setForm, onNext }) {
  const [errors, setErrors] = useState({})

  const change = (name, value) => {
    const isBirth = ['year', 'month', 'day'].includes(name)
    setForm((form) => (isBirth ? changeBirth(form, name, value) : { ...form, [name]: value }))
    setErrors((errors) => ({ ...errors, [isBirth ? 'birthDate' : name]: '' }))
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
            <BirthSelect id="signup-birthDate" value={form} onChange={change} describedBy="signup-birthDate-message" />
            {message('birthDate')}
          </fieldset>

          <div className="field">
            <label className="field-label" htmlFor="signup-region">거주 지역</label>
            <RegionSelect id="signup-region" value={form.region} onChange={(value) => change('region', value)}
              describedBy="signup-region-message" />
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

          <TermsAgree id="signup-termsAgreed" agreed={form.termsAgreed} onChange={(value) => change('termsAgreed', value)} />
          {message('termsAgreed')}
        </div>
        <button className="big-button blue signup-button">회원가입하기</button>
        <div className="signup-login">
          이미 계정이 있나요? <Link to="/login">로그인하기</Link>
        </div>
      </form>
    </main>
  )
}

export default Signup
