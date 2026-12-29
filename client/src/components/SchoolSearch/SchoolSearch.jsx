import { useEffect, useState } from 'react'
import { request } from '../../api.js'
import './SchoolSearch.css'

/** 목록에서 고르면 onChoose(학교)를, 글자를 고치면 onChoose(null, 적은 글자)를 부른다. */
function SchoolSearch({ id, label, placeholder = '학교 이름이나 학과를 검색해주세요', school, onChoose }) {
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
    onChoose(null, value)
  }

  const choose = (school) => {
    setKeyword(school.name)
    setResults([])
    onChoose(school)
  }

  return (
    <div className="field school-search">
      <label className="field-label" htmlFor={id}>{label}</label>
      <div className="field-box">
        <input id={id} placeholder={placeholder} autoComplete="off" value={keyword}
          onChange={(e) => type(e.target.value)} />
      </div>
      {results.length > 0 && (
        <ul className="school-search-results">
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

export default SchoolSearch
