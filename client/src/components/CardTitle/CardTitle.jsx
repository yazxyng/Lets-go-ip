import { Link } from 'react-router-dom'
import Icon from '../Icon/Icon.jsx'
import './CardTitle.css'

/** 카드 제목 줄. 오른쪽 화살표를 누르면 to 화면으로 가거나, onToggle이 있으면 카드를 펼치고 접는다. */
function CardTitle({ title, to, open, onToggle, children }) {
  return (
    <div className="card-title">
      <h2>{title}</h2>
      {children}
      {to && <Link to={to} aria-label={`${title} 더 보기`}><Icon name="arrow" size={26} /></Link>}
      {onToggle && (
        <button type="button" className={open ? 'card-more open' : 'card-more'} aria-expanded={open}
          aria-label={`${title} 모두 보기`} onClick={onToggle}>
          <Icon name="arrow" size={26} />
        </button>
      )}
    </div>
  )
}

export default CardTitle
