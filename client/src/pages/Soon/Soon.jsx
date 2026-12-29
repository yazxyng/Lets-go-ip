import '../../styles/card.css'
import './Soon.css'

/** 디자인이 나오기 전까지 보여주는 임시 화면 */
function Soon({ title }) {
  return (
    <section className="card outlined soon">
      <h1>{title}</h1>
      <p>이 화면은 준비하고 있어요.</p>
    </section>
  )
}

export default Soon
