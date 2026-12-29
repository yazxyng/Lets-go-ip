import { useState } from 'react'
import CheckRow from '../../components/CheckRow/CheckRow.jsx'
import Icon from '../../components/Icon/Icon.jsx'
import { addDays, addMonths, calendarDays } from '../../date.js'

const WEEK = ['일', '월', '화', '수', '목', '금', '토']
const MARKS = { done: '완료한 날', left: '남은 날', deadline: '마감하는 날' }

/** 날짜 아래에 붙이는 표시. 카드를 하지 않고 지나간 날은 비워둔다. */
function markOf(date, { today, deadline }, cards) {
  if (date === deadline) return 'deadline'
  if (cards.length > 0 && cards.every((card) => card.done)) return 'done'
  return date >= today && date < deadline ? 'left' : null
}

function emptyMessage(date, { today, deadline, busyDays }) {
  if (date > deadline) return '원서 접수가 끝난 뒤예요.'
  if (date < today) return '이날 완료한 카드는 없어요.'
  if (busyDays.includes(date)) return '쉬는 날이에요. 푹 쉬어요!'
  if (date === deadline) return '원서 접수를 마감하는 날이에요.'
  return '비어 있는 날이에요. 편하게 보내요!'
}

function Mark({ type }) {
  if (type === 'deadline') return <Icon name="star" size={14} />
  return <span className={type ? `plan-dot ${type}` : 'plan-dot'} aria-hidden="true" />
}

/** 가운데 글자와 앞뒤로 옮기는 화살표 */
function Mover({ text, unit, onMove }) {
  return (
    <div className="plan-title plan-mover">
      <button type="button" className="back" aria-label={`이전 ${unit}`} onClick={() => onMove(-1)}><Icon name="arrow" size={26} /></button>
      <h2 aria-live="polite">{text}</h2>
      <button type="button" aria-label={`다음 ${unit}`} onClick={() => onMove(1)}><Icon name="arrow" size={26} /></button>
    </div>
  )
}

function Calendar({ plans, cards, onToggle }) {
  const [selected, setSelected] = useState(plans.today)
  const [month, setMonth] = useState(plans.today.slice(0, 7))
  const cardsOn = (date) => cards.filter((card) => card.date === date)
  const shown = cardsOn(selected)
  const [year, monthNumber, day] = selected.split('-').map(Number)

  /** 다른 달의 날짜를 고르면 달력도 그 달로 넘긴다. */
  const select = (date) => {
    setSelected(date)
    setMonth(date.slice(0, 7))
  }

  return (
    <>
      <section className="card">
        <Mover text={`${Number(month.slice(0, 4))}년 ${Number(month.slice(5))}월`} unit="달"
          onMove={(count) => setMonth(addMonths(month, count))} />
        <div className="plan-days">
          {WEEK.map((name) => <span key={name} className="plan-week">{name}</span>)}
          {calendarDays(month).map((date) => {
            const mark = markOf(date, plans, cardsOn(date))
            const names = ['plan-day', date === selected && 'on', !date.startsWith(month) && 'other']
            return (
              <button key={date} type="button" className={names.filter(Boolean).join(' ')} aria-pressed={date === selected}
                aria-current={date === plans.today ? 'date' : undefined}
                aria-label={`${Number(date.slice(5, 7))}월 ${Number(date.slice(8))}일${mark ? `, ${MARKS[mark]}` : ''}`}
                onClick={() => select(date)}>
                {Number(date.slice(8))}
                <Mark type={mark} />
              </button>
            )
          })}
        </div>
        <div className="plan-marks">
          {Object.entries(MARKS).map(([type, label]) => <span key={type}><Mark type={type} />{label}</span>)}
        </div>
      </section>

      <section className="card">
        <Mover text={`${year}년 ${monthNumber}월 ${day}일`} unit="날" onMove={(count) => select(addDays(selected, count))} />
        {shown.length === 0 && <p className="plan-empty">{emptyMessage(selected, plans)}</p>}
        {shown.map((card) => <CheckRow key={card.id} card={card} onToggle={onToggle} />)}
      </section>
    </>
  )
}

export default Calendar
