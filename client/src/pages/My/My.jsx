import { useCallback, useEffect, useState } from 'react'
import { Link, useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import MyCard from '../../components/MyCard/MyCard.jsx'
import SearchBar from '../../components/SearchBar/SearchBar.jsx'
import { readSavedTips } from '../../savedTips.js'
import '../../styles/card.css'
import Account from './Account.jsx'
import './My.css'
import PlanSetting from './PlanSetting.jsx'

function My() {
  const { user, photo, notify, onError } = useOutletContext()
  const [summary, setSummary] = useState()
  const [counts, setCounts] = useState({})

  const loadSummary = useCallback(() => request('GET', '/plans/summary').then(setSummary).catch(onError), [onError])

  useEffect(() => {
    loadSummary()
    Promise.all([request('GET', '/saved-schools'), request('GET', '/grades')])
      .then(([schools, semesters]) => setCounts({
        schools: schools.length,
        grades: semesters.reduce((sum, semester) => sum + semester.grades.length, 0),
      }))
      .catch(onError)
  }, [loadSummary, onError])

  if (!user) return null

  return (
    <>
      <SearchBar />
      <MyCard user={user} photo={photo} summary={summary} to="/my/edit" icon="edit" label="정보 수정" />

      <section className="card">
        <h2>보관함</h2>
        <div className="my-boxes">
          <button type="button" className="my-box" onClick={() => notify('저장한 학교 목록은 준비하고 있어요.')}>
            저장한 학교<strong>{counts.schools ?? '-'}곳</strong>
          </button>
          <button type="button" className="my-box" onClick={() => notify('성적 기록은 준비하고 있어요.')}>
            성적 기록<strong>{counts.grades ?? '-'}건</strong>
          </button>
          <Link className="my-box" to="/prepare/interview">스크랩<strong>{readSavedTips().length}개</strong></Link>
        </div>
      </section>

      <PlanSetting onChangePeriod={loadSummary} />

      <section className="card">
        <h2>알림 및 이용 지원</h2>
        <button type="button" className="my-row" onClick={() => notify('알림은 준비하고 있어요.')}>
          조용한 알림 설정<span className="my-pill">준비 중</span>
        </button>
        <Link className="my-row" to="/my/contact">전형 정보 오류 제보 / 문의</Link>
        <Link className="my-row" to="/my/faq">자주 묻는 질문 (FAQ)</Link>
      </section>

      <Account />
    </>
  )
}

export default My
