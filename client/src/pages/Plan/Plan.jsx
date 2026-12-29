import { useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import '../../styles/card.css'
import { cardsOf, usePlans } from '../../usePlans.js'
import Calendar from './Calendar.jsx'
import './Plan.css'
import Steps from './Steps.jsx'

const VIEWS = ['단계별 일정', '달력']

function Plan() {
  const { notify } = useOutletContext()
  const { plans, toggle } = usePlans()
  const [view, setView] = useState(VIEWS[0])

  /** 오늘이 아닌 날의 카드를 누르면 카드가 다른 날로 옮겨가므로 알려준다. */
  const toggleCard = async (card) => {
    if (!(await toggle(card)) || card.date === plans.today) return
    notify(card.done ? '완료를 취소하고 일정에 다시 넣었어요.' : '해냈어요! 오늘 한 카드로 적어둘게요.')
  }

  const cards = plans && cardsOf(plans)

  return (
    <>
      <div className="plan-views">
        {VIEWS.map((name) => (
          <button key={name} type="button" aria-pressed={view === name} className={view === name ? 'on' : ''}
            onClick={() => setView(name)}>
            {name}
          </button>
        ))}
      </div>
      {plans && (view === '달력'
        ? <Calendar plans={plans} cards={cards} onToggle={toggleCard} />
        : <Steps today={plans.today} cards={cards} onToggle={toggleCard} />)}
    </>
  )
}

export default Plan
