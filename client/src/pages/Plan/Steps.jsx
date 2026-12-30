import CheckRow from '../../components/CheckRow/CheckRow.jsx'
import { emptyMessage } from './emptyMessage.js'

const TRACKS = { RESEARCH: '전형 파악', ESSAY: '자소서', PORTFOLIO: '포트폴리오', INTERVIEW: '면접' }

/** 예: 2027-01-04 → 1.4 */
const shortDate = (date) => date.slice(5).split('-').map(Number).join('.')

/** 오늘부터 날짜마다 카드 하나씩. 오늘은 할 일이 없어도 보여주고, 지난 날은 달력에서 본다. */
function Steps({ plans, cards, onToggle }) {
  const { today } = plans
  const dates = [...new Set([today, ...cards.map((card) => card.date).filter((date) => date > today)])]

  return dates.map((date) => {
    const shown = cards.filter((card) => card.date === date)
    return (
      <section key={date} className="card">
        <h2 className="plan-title"><time dateTime={date}>{shortDate(date)}</time></h2>
        {shown.length === 0 && <p className="plan-empty">{emptyMessage(date, plans)}</p>}
        {shown.map((card) => (
          <CheckRow key={card.id} card={card} onToggle={onToggle}>
            <span className="plan-track">{TRACKS[card.track]}</span>
          </CheckRow>
        ))}
      </section>
    )
  })
}

export default Steps
