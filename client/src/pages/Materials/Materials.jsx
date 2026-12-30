import { useEffect, useState } from 'react'
import { Link, useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import '../../styles/card.css'
import Material from './Material.jsx'
import './Materials.css'

const TRACKS = [
  { track: 'ESSAY', name: '자소서' },
  { track: 'INTERVIEW', name: '면접' },
  { track: 'PORTFOLIO', name: '포트폴리오' },
  { track: 'RESEARCH', name: '전형 파악' },
]

/** 카드에 적은 글과 면접 답변을 모아 보는 재료함 */
function Materials() {
  const { notes, onError } = useOutletContext()
  const [answers, setAnswers] = useState(null)
  const [track, setTrack] = useState('ESSAY')

  useEffect(() => {
    request('GET', '/interview-questions')
      .then(({ questions }) => setAnswers(questions.filter((question) => question.answer)))
      .catch(onError)
  }, [onError])

  if (!notes || !answers) return null

  const countOf = (name) => notes.filter((note) => note.track === name).length + (name === 'INTERVIEW' ? answers.length : 0)
  const shown = notes.filter((note) => note.track === track)

  return (
    <section className="card">
      <h2>재료함</h2>
      <p className="materials-guide">카드에 적은 글이 여기에 모여요. 자소서를 쓸 때 꺼내 보세요.</p>
      <div className="materials-tracks">
        {TRACKS.map((item) => (
          <button key={item.track} type="button" className={track === item.track ? 'pill on' : 'pill'}
            aria-pressed={track === item.track} onClick={() => setTrack(item.track)}>
            {item.name} {countOf(item.track)}
          </button>
        ))}
      </div>

      {countOf(track) === 0 && (
        <p className="materials-empty">
          아직 비어 있어요. <Link to="/plan">플랜</Link>에서 카드 제목을 누르면 글을 적을 수 있어요.
        </p>
      )}
      {shown.map((note) => <Material key={note.cardId} title={note.cardTitle} text={note.text} note={note} />)}
      {track === 'INTERVIEW' && answers.map((item) => (
        <Material key={`answer-${item.id}`} title={item.question} text={item.answer} />
      ))}
      {track === 'INTERVIEW' && <Link className="materials-link" to="/prepare/interview">면접 모의 질문 하러 가기</Link>}
    </section>
  )
}

export default Materials
