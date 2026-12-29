import { useState } from 'react'
import { useNavigate, useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import BirthSelect from '../../components/BirthSelect/BirthSelect.jsx'
import CheckIcon from '../../components/CheckIcon.jsx'
import RegionSelect from '../../components/RegionSelect/RegionSelect.jsx'
import SchoolSearch from '../../components/SchoolSearch/SchoolSearch.jsx'
import TermsAgree from '../../components/TermsAgree/TermsAgree.jsx'
import { changeBirth, isTooYoung, MIN_AGE, today } from '../../date.js'
import '../../styles/card.css'
import './MyEdit.css'
import PhotoEdit from './PhotoEdit.jsx'

function toForm(user) {
  const [year = '', month = '', day = ''] = user.birthDate?.split('-') ?? []
  return {
    loginId: user.loginId ?? '', password: '', passwordConfirm: '', currentPassword: '',
    name: user.name ?? '', year, month, day, region: user.region ?? '',
    school: user.school, schoolKeyword: user.school?.name ?? '', department: user.department ?? '',
    deadline: user.deadline, email: user.email ?? '',
    // 중복 확인을 마친 값. 원래 쓰던 값은 확인하지 않아도 된다.
    checkedLoginId: user.loginId, checkedEmail: user.email,
  }
}

const needsPassword = (form, user) =>
  form.loginId !== user.loginId || form.email !== user.email || form.password !== ''

function findErrors(form, user) {
  const errors = {}
  if (!form.loginId || form.checkedLoginId !== form.loginId) errors.loginId = '아이디 중복 확인을 해주세요.'
  if (form.password && !/^[!-~]{8,64}$/.test(form.password))
    errors.password = '비밀번호는 영어, 숫자, 특수문자로 8자 이상 써주세요.'
  if (form.password !== form.passwordConfirm) errors.passwordConfirm = '비밀번호가 서로 달라요.'
  if (needsPassword(form, user) && !form.currentPassword) errors.currentPassword = '지금 비밀번호를 적어주세요.'
  if (!form.name.trim()) errors.name = '이름을 적어주세요.'
  if (!form.year || !form.month || !form.day) errors.birthDate = '생년월일을 골라주세요.'
  else if (isTooYoung(form)) errors.birthDate = `만 ${MIN_AGE}세부터 쓸 수 있어요.`
  if (!form.region) errors.region = '거주 지역을 골라주세요.'
  if (!form.school && form.schoolKeyword.trim()) errors.school = '검색 결과에서 학교를 골라주세요.'
  if (!form.deadline || (form.deadline !== user.deadline && form.deadline < today()))
    errors.deadline = '원서 접수 마감일을 오늘이나 그 이후로 골라주세요.'
  if (!form.email || form.checkedEmail !== form.email) errors.email = '이메일 중복 확인을 해주세요.'
  return errors
}

function MyEdit() {
  const { user } = useOutletContext()
  return user && <EditForm user={user} />
}

function EditForm({ user }) {
  const navigate = useNavigate()
  const { setUser, notify } = useOutletContext()
  const [form, setForm] = useState(() => toForm(user))
  const [errors, setErrors] = useState({})
  const [sending, setSending] = useState(false)

  const showError = (name, message) => setErrors((errors) => ({ ...errors, [name]: message }))

  const change = (name, value) => {
    const isBirth = ['year', 'month', 'day'].includes(name)
    setForm((form) => (isBirth ? changeBirth(form, name, value) : { ...form, [name]: value }))
    showError(isBirth ? 'birthDate' : name, '')
  }

  const chooseSchool = (school, keyword = '') => {
    setForm((form) => ({ ...form, school, schoolKeyword: keyword, department: '' }))
    showError('school', '')
  }

  const check = async (name, checkedName, value, send, usedMessage) => {
    try {
      const available = value === user[name] || (await send()).available
      if (available) setForm((form) => ({ ...form, [checkedName]: value }))
      showError(name, available ? '' : usedMessage)
    } catch (e) {
      showError(name, e.message)
    }
  }

  const checkLoginId = () => {
    const { loginId } = form
    if (!/^[a-z0-9_]{4,20}$/.test(loginId)) showError('loginId', '아이디는 영어 소문자, 숫자, _로 4~20자까지 쓸 수 있어요.')
    else check('loginId', 'checkedLoginId', loginId, () => request('GET', `/auth/login-ids/${loginId}`),
      '이미 쓰고 있는 아이디예요. 다른 아이디를 골라주세요.')
  }
  const checkEmail = () => check('email', 'checkedEmail', form.email,
    () => request('POST', '/auth/email-check', { email: form.email }), '이미 가입한 이메일이에요.')

  const submit = async (event) => {
    event.preventDefault()
    const found = findErrors(form, user)
    setErrors(found)
    const first = Object.keys(found)[0]
    if (first) {
      document.getElementById(`edit-${first}`)?.focus()
      return
    }
    setSending(true)
    try {
      setUser(await request('PUT', '/users/me/profile', {
        loginId: form.loginId,
        currentPassword: form.currentPassword || null,
        newPassword: form.password || null,
        name: form.name,
        birthDate: `${form.year}-${form.month}-${form.day}`,
        region: form.region,
        email: form.email,
        schoolId: form.school?.id ?? null,
        schoolType: user.schoolType,
        department: form.department,
        deadline: form.deadline,
      }))
      notify('정보를 저장했어요.')
      navigate('/my')
    } catch (e) {
      showError('form', e.message)
      setSending(false)
    }
  }

  const input = (name, props) => (
    <input id={`edit-${name}`} value={form[name]} onChange={(e) => change(name, e.target.value)}
      aria-invalid={Boolean(errors[name])} aria-describedby={`edit-${name}-message`} {...props} />
  )
  const message = (name, success) => (
    <p id={`edit-${name}-message`} className={errors[name] ? 'message error' : 'message'} aria-live="polite">
      {errors[name] || success}
    </p>
  )
  const label = (name, text) => <label className="field-label" htmlFor={`edit-${name}`}>{text}</label>

  const loginIdChecked = form.loginId !== '' && form.checkedLoginId === form.loginId
  const emailChecked = form.email !== '' && form.checkedEmail === form.email
  // 예전 학과 이름이 지금 목록에 없어도 고른 값이 사라지지 않게 한다.
  const departments = [...new Set([form.department, ...(form.school?.departments ?? [])])].filter(Boolean)

  return (
    <form className="card edit" onSubmit={submit} noValidate>
      <div className="edit-title">
        <h2>정보 수정</h2>
        <button aria-label="저장" disabled={sending}><CheckIcon on /></button>
      </div>
      <PhotoEdit />

      <div className="field">
        {label('loginId', '아이디')}
        <div className="field-box">
          {input('loginId', { placeholder: '아이디를 입력해주세요', autoComplete: 'username', autoCapitalize: 'none' })}
          <CheckIcon on={loginIdChecked} />
          <button type="button" className="small-button on" onClick={checkLoginId}>중복 확인</button>
        </div>
        {message('loginId', loginIdChecked && form.loginId !== user.loginId && '쓸 수 있는 아이디예요.')}
      </div>

      <div className="field">
        {label('password', '비밀번호')}
        <div className="field-box">
          {input('password', { type: 'password', placeholder: '바꿀 때만 입력해주세요', autoComplete: 'new-password' })}
        </div>
        {message('password')}
      </div>

      <div className="field">
        {label('passwordConfirm', '비밀번호 확인')}
        <div className="field-box">
          {input('passwordConfirm', { type: 'password', placeholder: '바꿀 때만 입력해주세요', autoComplete: 'new-password' })}
          <CheckIcon on={form.password !== '' && form.password === form.passwordConfirm} />
        </div>
        {message('passwordConfirm')}
      </div>

      <hr className="edit-line" />

      <div className="field">
        {label('name', '이름')}
        <div className="field-box">
          {input('name', { placeholder: '이름을 입력해주세요', autoComplete: 'name', maxLength: 20 })}
        </div>
        {message('name')}
      </div>

      <fieldset className="field">
        <legend className="field-label">생년월일</legend>
        <BirthSelect id="edit-birthDate" value={form} onChange={change} describedBy="edit-birthDate-message" />
        {message('birthDate')}
      </fieldset>

      <div className="field">
        {label('region', '거주 지역')}
        <RegionSelect id="edit-region" value={form.region} onChange={(value) => change('region', value)}
          describedBy="edit-region-message" />
        {message('region')}
      </div>

      <SchoolSearch id="edit-school" label="희망 학교 · 학과" placeholder="희망 학교를 검색해주세요" school={form.school}
        onChoose={chooseSchool} />
      {form.school && (
        <div className="field edit-close">
          <div className="field-box">
            <select aria-label="희망 학과" value={form.department} onChange={(e) => change('department', e.target.value)}>
              <option value="">학과는 나중에 고를게요</option>
              {departments.map((name) => <option key={name}>{name}</option>)}
            </select>
          </div>
        </div>
      )}
      {errors.school && <div className="field edit-close">{message('school')}</div>}

      <div className="field">
        {label('deadline', '원서 접수 마감일')}
        <div className="field-box">{input('deadline', { type: 'date', min: today() })}</div>
        {message('deadline', '바꾸면 남은 일정을 이 날짜에 맞춰 다시 짜요.')}
      </div>

      <div className="field">
        {label('email', '이메일')}
        <div className="field-box">
          {input('email', { type: 'email', placeholder: '이메일을 입력해주세요', autoComplete: 'email' })}
          <CheckIcon on={emailChecked} />
          <button type="button" className="small-button on" onClick={checkEmail}>중복 확인</button>
        </div>
        {message('email', emailChecked && form.email !== user.email && '쓸 수 있는 이메일이에요.')}
      </div>

      <TermsAgree agreed onChange={(agreed) =>
        showError('terms', agreed ? '' : '동의를 취소하려면 마이페이지 아래의 회원 탈퇴를 눌러주세요.')} />
      {message('terms')}

      {needsPassword(form, user) && (
        <div className="field edit-current">
          {label('currentPassword', '지금 비밀번호')}
          <div className="field-box">
            {input('currentPassword', { type: 'password', placeholder: '지금 쓰는 비밀번호', autoComplete: 'current-password' })}
          </div>
          {message('currentPassword', '아이디, 비밀번호, 이메일을 바꿀 때 한 번 더 확인해요.')}
        </div>
      )}
      <p className="message error" role="alert">{errors.form}</p>
      <button className="big-button yellow edit-save" disabled={sending}>{sending ? '저장하고 있어요' : '저장하기'}</button>
    </form>
  )
}

export default MyEdit
