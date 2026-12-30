import { useEffect, useState } from 'react'
import { Link, useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import '../../styles/card.css'
import CardTitle from '../CardTitle/CardTitle.jsx'
import './MockInterview.css'

const MAX_LENGTH = 1000

/** 프로필에서 정한 학과에 맞는 연습용 질문. 적은 답변은 질문마다 저장한다. */
function MockInterview() {
  const { notify, onError } = useOutletContext()
  const [data, setData] = useState(null)
  const [index, setIndex] = useState(0)
  // 저장하지 않은 답변. 다른 질문을 보고 와도 남아 있게 질문 id로 모아둔다.
  const [drafts, setDrafts] = useState({})
  const [sending, setSending] = useState(false)
  const [showAnswers, setShowAnswers] = useState(false)

  useEffect(() => {
    request('GET', '/interview-questions').then((loaded) => {
      setData(loaded)
      // 아직 답하지 않은 질문부터 보여준다.
      setIndex(Math.max(0, loaded.questions.findIndex((question) => !question.answer)))
    }).catch(onError)
  }, [onError])

  if (!data) return null

  const { department, questions } = data
  const question = questions[index]
  const draft = drafts[question.id] ?? question.answer ?? ''
  const changed = draft !== (question.answer ?? '')
  const answered = questions.filter(({ answer }) => answer)

  const save = async (event) => {
    event.preventDefault()
    setSending(true)
    try {
      await request('PUT', `/interview-questions/${question.id}/answer`, { text: draft })
      const answer = draft.trim() ? draft : null
      setData({ ...data, questions: questions.map((item) => (item.id === question.id ? { ...item, answer } : item)) })
      setDrafts({ ...drafts, [question.id]: undefined })
      notify(answer ? '답변을 저장했어요.' : '답변을 지웠어요.')
    } catch (e) {
      onError(e)
    }
    setSending(false)
  }

  return (
    <section className="card">
      <CardTitle title="면접 모의 질문">
        {department && <span className="mock-department">{department}</span>}
      </CardTitle>
      {!department && (
        <p className="mock-guide">
          <Link to="/my/edit">정보 수정</Link>에서 학과를 고르면 그 학과에 맞는 질문도 나와요.
        </p>
      )}

      <form onSubmit={save}>
        <p className="mock-type">{question.type}</p>
        <label className="mock-question" htmlFor="mock-answer">“{question.question}”</label>
        {question.tip && <p className="mock-tip">TIP. {question.tip}</p>}
        <textarea id="mock-answer" className="writing" rows={4} maxLength={MAX_LENGTH} placeholder="떠오르는 대로 한두 문장만 적어보세요"
          value={draft} onChange={(e) => setDrafts({ ...drafts, [question.id]: e.target.value })} />
        <p className="mock-notice">연습을 위한 모의 질문이에요. 실제 면접 질문과 다를 수 있어요.</p>
        {question.answer && !changed && <p className="mock-follow">이어서 물어본다면? “{question.followUp}”</p>}
        <div className="mock-buttons">
          <button className="pill on" disabled={sending || !changed}>저장하기</button>
          <button type="button" className="pill" onClick={() => setIndex((index + 1) % questions.length)}>다른 질문</button>
          {answered.length > 0 && (
            <button type="button" className="pill" aria-expanded={showAnswers} onClick={() => setShowAnswers(!showAnswers)}>
              {showAnswers ? '접기' : `내 답변 ${answered.length}개`}
            </button>
          )}
        </div>
      </form>

      {showAnswers && answered.length > 0 && (
        <ul className="mock-answers">
          {answered.map((item) => (
            <li key={item.id}>
              <button type="button" onClick={() => setIndex(questions.indexOf(item))}>
                <strong>{item.question}</strong>
                <span>{item.answer}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default MockInterview
