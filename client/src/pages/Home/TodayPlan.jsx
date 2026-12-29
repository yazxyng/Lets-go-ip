import { useState } from 'react'
import CardTitle from '../../components/CardTitle/CardTitle.jsx'
import CheckRow from '../../components/CheckRow/CheckRow.jsx'

const KINDS = ['원서', '면접']
const kindOf = (card) => (card.track === 'INTERVIEW' ? '면접' : '원서')

// 오늘 카드가 없는 이유에 맞는 말
const EMPTY_MESSAGES = {
  REST: '오늘은 쉬는 날이에요. 푹 쉬어요!',
  EMPTY: '오늘은 비어 있는 날이에요. 편하게 보내요!',
  FINISHED: '준비한 카드를 모두 해냈어요!',
  CLOSED: '원서 접수가 끝났어요. 여기까지 오느라 수고했어요!',
}

function TodayPlan({ today, condition, onChangeCondition, onToggle }) {
  const [chosenKind, setChosenKind] = useState(null)
  const [open, setOpen] = useState(false)

  const cards = today.bundles.flatMap((bundle) => bundle.cards)
  const waiting = cards.filter((card) => !card.done)
  // 직접 고르기 전에는 할 카드가 있는 쪽을 보여준다.
  const kind = chosenKind ?? kindOf(waiting[0] ?? cards[0] ?? {})
  const shown = waiting.filter((card) => kindOf(card) === kind)
  const done = cards.filter((card) => card.done && kindOf(card) === kind)
  const low = condition === 'LOW'

  const changeCondition = () => {
    setChosenKind(null)
    onChangeCondition(low ? 'NORMAL' : 'LOW')
  }

  return (
    <section className="card outlined">
      <CardTitle title="오늘의 플랜" to="/plan">
        {cards.length > 0 && KINDS.map((name) => (
          <button key={name} type="button" aria-pressed={kind === name} className={kind === name ? 'home-kind on' : 'home-kind'}
            onClick={() => setChosenKind(name)}>
            {name}
          </button>
        ))}
      </CardTitle>

      {cards.length === 0 && <p className="home-today">{EMPTY_MESSAGES[today.status]}</p>}
      {cards.length > 0 && shown.length === 0 && (
        <p className="home-today">{done.length ? `오늘 ${kind} 카드를 다 했어요!` : `오늘은 ${kind} 카드가 없어요.`}</p>
      )}
      {shown.map((card) => (
        <div key={card.id}>
          <p className="home-today">“{card.title}”</p>
          {open && (
            <div className="home-detail">
              <p>{card.doneCriteria}</p>
              {card.tip && <p className="home-tip-line">TIP. {card.tip}</p>}
              <button type="button" className="pill on" onClick={() => onToggle(card)}>다 했어요</button>
            </div>
          )}
        </div>
      ))}
      {done.map((card) => <CheckRow key={card.id} card={card} onToggle={onToggle} />)}
      {low && <p className="home-low">좋아요, 오늘은 한 장만 해요.</p>}

      {(waiting.length > 0 || low) && (
        <div className="home-buttons">
          <button type="button" className="pill" onClick={changeCondition}>{low ? '다시 괜찮아졌어' : '오늘은 조금 힘들어'}</button>
          {shown.length > 0 && (
            <button type="button" className="pill" aria-expanded={open} onClick={() => setOpen(!open)}>{open ? '접기' : '하러 가기'}</button>
          )}
        </div>
      )}
    </section>
  )
}

export default TodayPlan
