import { useOutletContext } from 'react-router-dom'
import CardTitle from '../../components/CardTitle/CardTitle.jsx'
import CheckRow from '../../components/CheckRow/CheckRow.jsx'
import ProgressBar from '../../components/ProgressBar/ProgressBar.jsx'

function Progress({ preparation, days, onToggle }) {
  const { notify } = useOutletContext()
  const { doneCount, totalCount, nextCard } = preparation
  // 다음에 할 카드 하나와 가장 최근에 완료한 카드 하나
  const lastDone = days.flatMap((day) => day.bundles.flatMap((bundle) => bundle.cards))
    .findLast((card) => card.done && card.track !== 'INTERVIEW')

  return (
    <section className="card">
      <CardTitle title="원서 준비 진행도" to="/prepare/application" />
      <ProgressBar label="원서 카드" done={doneCount} total={totalCount} />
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
