import { Link } from 'react-router-dom'
import Icon from '../../components/Icon/Icon.jsx'

/** 카드 제목 줄. 오른쪽 화살표를 누르면 to 화면으로 간다. */
function CardTitle({ title, to, children }) {
  return (
    <div className="home-title">
      <h2>{title}</h2>
      {children}
      <Link to={to} aria-label={`${title} 더 보기`}><Icon name="arrow" size={26} /></Link>
    </div>
  )
}

export default CardTitle
