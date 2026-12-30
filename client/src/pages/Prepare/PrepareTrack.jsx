import { useState } from 'react'
import { Link } from 'react-router-dom'
import CardTitle from '../../components/CardTitle/CardTitle.jsx'
import CheckRow from '../../components/CheckRow/CheckRow.jsx'
import MockInterview from '../../components/MockInterview/MockInterview.jsx'
import ProgressBar from '../../components/ProgressBar/ProgressBar.jsx'
import Tips from '../../components/Tips/Tips.jsx'
import '../../styles/card.css'
import './Prepare.css'
import { cardsOf, usePlans } from '../../usePlans.js'

const COUNT = 5

/** 원서 준비와 면접 준비. 면접이면 모의 질문과 꿀팁도 보여준다. */
function PrepareTrack({ title, interview = false }) {
  const { plans, toggle } = usePlans()
  const [open, setOpen] = useState(false)

  if (!plans) return null

  const cards = cardsOf(plans).filter((card) => (card.track === 'INTERVIEW') === interview)
  const doneCount = cards.filter((card) => card.done).length
  // 접었을 때는 마지막에 한 카드 하나와 다음에 할 카드를 보여준다. 다 했으면 마지막 카드들을 보여준다.
  const next = cards.findIndex((card) => !card.done)
  const start = Math.max(0, Math.min(next < 0 ? cards.length : next - 1, cards.length - COUNT))
  const shown = open ? cards : cards.slice(start, start + COUNT)

  return (
    <>
      <section className="card">
        <CardTitle title={`${title} 준비 진행도`} open={open} onToggle={cards.length > COUNT ? () => setOpen(!open) : undefined} />
        <ProgressBar label={`${title} 카드`} done={doneCount} total={cards.length} />
        {shown.map((card) => <CheckRow key={card.id} card={card} onToggle={toggle} />)}
        <Link className="pill prepare-materials" to="/materials">재료함 보기</Link>
      </section>
      {interview && <MockInterview />}
      {interview && <Tips />}
    </>
  )
}

export default PrepareTrack
