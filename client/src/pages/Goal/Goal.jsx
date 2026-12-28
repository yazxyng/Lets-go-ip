import { useEffect, useState } from 'react'
import { request } from '../../api.js'
import Logo from '../../components/Logo/Logo.jsx'
import './Goal.css'

const TYPES = [
  { value: 'MEISTER', label: '마이스터고' },
  { value: 'SPECIALIZED', label: '특성화고' },
]
const today = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(new Date())

/** 플래너가 일정을 만들 때 쓰는 목표 학교와 원서 마감일 */
function Goal({ onBack, onSubmit }) {
  const [undecided, setUndecided] = useState(false)
  const [school, setSchool] = useState(null)
  const [schoolType, setSchoolType] = useState('')
  const [department, setDepartment] = useState('')
  const [deadline, setDeadline] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    if (undecided ? !schoolType : !school) {
      setError(undecided ? '마이스터고와 특성화고 중에 골라주세요.' : '목표 학교를 골라주세요.')
      return
    }
    if (!deadline || deadline < today()) {
      setError('원서 접수 마감일을 오늘이나 그 이후로 골라주세요.')
      return
    }
    setSending(true)
    setError('')
    try {
      await onSubmit(undecided ? { schoolType, deadline } : { schoolId: school.id, department, deadline })
    } catch (e) {
      setError(e.message)
      setSending(false)
    }
  }

  const chooseSchool = (school) => {
    setSchool(school)
    setDepartment('')
    setError('')
  }

  return (
    <main className="gradient-page goal">
      <Logo />
      <form onSubmit={submit} noValidate>
        <div className="form-card goal-card">
          <h1 className="goal-title">어느 학교에 가고 싶어요?</h1>

          {undecided ? (
            <fieldset className="field">
              <legend className="field-label">학교 유형</legend>
              <div className="goal-types">
                {TYPES.map(({ value, label }) => (
                  <button key={value} type="button" aria-pressed={schoolType === value}
                    className={schoolType === value ? 'goal-type on' : 'goal-type'} onClick={() => setSchoolType(value)}>
                    {label}
                  </button>
                ))}
              </div>
            </fieldset>
          ) : (
            <SchoolSearch school={school} onChoose={chooseSchool} />
          )}
          <button type="button" className="goal-link" onClick={() => { setUndecided(!undecided); setError('') }}>
            {undecided ? '학교를 검색할래요' : '아직 못 정했어요'}
          </button>

          {!undecided && school && (
            <div className="field">
              <label className="field-label" htmlFor="goal-department">학과 (선택)</label>
              <div className="field-box">
                <select id="goal-department" value={department} onChange={(e) => setDepartment(e.target.value)}>
                  <option value="">나중에 고를게요</option>
                  {school.departments.map((name) => <option key={name}>{name}</option>)}
                </select>
              </div>
            </div>
          )}

          <div className="field">
            <label className="field-label" htmlFor="goal-deadline">원서 접수 마감일</label>
            <div className="field-box">
              <input id="goal-deadline" type="date" min={today()} value={deadline}
                onChange={(e) => setDeadline(e.target.value)} />
            </div>
            <p className="message">이 날짜에 맞춰 할 일을 나눠줄게요. 나중에 바꿀 수 있어요.</p>
          </div>
          <p className="message error" role="alert">{error}</p>
        </div>
        <button className="big-button blue goal-button" disabled={sending}>
          {sending ? '가입하고 있어요' : '가입 끝내기'}
        </button>
        <button type="button" className="goal-link goal-back" onClick={onBack} disabled={sending}>이전으로</button>
      </form>
    </main>
  )
}

function SchoolSearch({ school, onChoose }) {
  const [keyword, setKeyword] = useState(school?.name ?? '')
  const [results, setResults] = useState([])
  const [message, setMessage] = useState('')

  useEffect(() => {
    if (!keyword.trim() || keyword === school?.name) return undefined
    let ignore = false
    // 글자를 다 칠 때까지 잠깐 기다렸다가 한 번만 찾는다.
    const timer = setTimeout(async () => {
      try {
        const { schools } = await request('GET', `/schools?size=5&keyword=${encodeURIComponent(keyword)}`)
        if (ignore) return
        setResults(schools)
        setMessage(schools.length ? '' : '찾는 학교가 없어요. 이름을 조금만 적어보세요.')
      } catch (e) {
        if (!ignore) setMessage(e.message)
      }
    }, 300)
    return () => {
      ignore = true
      clearTimeout(timer)
    }
  }, [keyword, school])

  const type = (value) => {
    setKeyword(value)
    setResults([])
    setMessage('')
    if (school) onChoose(null)
  }

  const choose = (school) => {
    setKeyword(school.name)
    setResults([])
    onChoose(school)
  }

  return (
    <div className="field goal-search">
      <label className="field-label" htmlFor="goal-school">목표 학교</label>
      <div className="field-box">
        <input id="goal-school" placeholder="학교 이름이나 학과를 검색해주세요" autoComplete="off" value={keyword}
          onChange={(e) => type(e.target.value)} />
      </div>
      {results.length > 0 && (
        <ul className="goal-results">
          {results.map((school) => (
            <li key={school.id}>
              <button type="button" onClick={() => choose(school)}>
                {school.name}<span>{school.region}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
      <p className="message" aria-live="polite">{message}</p>
    </div>
  )
}

export default Goal
