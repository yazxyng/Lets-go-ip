import { useState } from 'react'
import CheckRow from '../../components/CheckRow/CheckRow.jsx'

const STEPS = [
  { track: 'RESEARCH', name: '전형 파악' },
  { track: 'ESSAY', name: '자소서' },
  { track: 'PORTFOLIO', name: '포트폴리오' },
  { track: 'INTERVIEW', name: '면접' },
]

/** 예: 2027-01-04 → 1.4 */
const shortDate = (date) => date.slice(5).split('-').map(Number).join('.')

/** 준비 단계 네 칸. 누르면 그 단계의 카드를 날짜 순서로 보여준다. */
function Steps({ today, cards, onToggle }) {
  const [chosen, setChosen] = useState(null)
  // 직접 고르기 전에는 다음에 할 카드가 있는 단계를 보여준다.
  const track = chosen ?? (cards.find((card) => !card.done) ?? cards.at(-1))?.track ?? STEPS[0].track
  const cardsIn = (step) => cards.filter((card) => card.track === step)
  const shown = cardsIn(track)

  return (
    <>
      <section className="card">
        <h2 className="plan-title">{shortDate(today)}</h2>
        <div className="plan-steps">
          {STEPS.map((step) => {
            const stepCards = cardsIn(step.track)
            return (
              <button key={step.track} type="button" aria-pressed={track === step.track}
                className={track === step.track ? 'plan-step on' : 'plan-step'} onClick={() => setChosen(step.track)}>
                <strong>{step.name}</strong>
                <span>{stepCards.filter((card) => card.done).length} / {stepCards.length}</span>
              </button>
            )
          })}
        </div>
      </section>

      <section className="card">
        <h2 className="plan-title">{STEPS.find((step) => step.track === track).name}</h2>
        {shown.length === 0 && <p className="plan-empty">지금 일정에는 이 단계 카드가 없어요.</p>}
        {shown.map((card) => (
          <div key={card.id} className="plan-row">
            <CheckRow card={card} onToggle={onToggle} />
            <time dateTime={card.date}>{shortDate(card.date)}</time>
          </div>
        ))}
      </section>
    </>
  )
}

export default Steps
