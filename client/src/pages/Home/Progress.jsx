import { useOutletContext } from 'react-router-dom'
import CardTitle from './CardTitle.jsx'
import CheckRow from './CheckRow.jsx'

function Progress({ preparation, days, onToggle }) {
  const { notify } = useOutletContext()
  const { doneCount, totalCount, nextCard } = preparation
  const percent = totalCount ? Math.round((doneCount / totalCount) * 100) : 0
  // 다음에 할 카드 하나와 가장 최근에 완료한 카드 하나
  const lastDone = days.flatMap((day) => day.bundles.flatMap((bundle) => bundle.cards))
    .findLast((card) => card.done && card.track !== 'INTERVIEW')

  return (
    <section className="card">
      <CardTitle title="원서 준비 진행도" to="/prepare" />
      <p className="home-count">원서 카드 {doneCount} / {totalCount} 완료 <span>{percent}%</span></p>
      <div className="home-bar" aria-hidden="true"><div style={{ width: `${percent}%` }} /></div>
      {nextCard && <CheckRow key={nextCard.id} card={nextCard} onToggle={onToggle} />}
      {lastDone && <CheckRow key={lastDone.id} card={lastDone} onToggle={onToggle} />}
      <div className="home-buttons">
        <button type="button" className="pill" onClick={() => notify('성적 화면은 준비하고 있어요.')}>성적 산출 해보기</button>
        <button type="button" className="pill" onClick={() => notify('재료함은 준비하고 있어요.')}>재료 확인하기</button>
      </div>
    </section>
  )
}

export default Progress
