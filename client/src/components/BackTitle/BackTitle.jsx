import { Link } from 'react-router-dom'
import Icon from '../Icon/Icon.jsx'
import './BackTitle.css'

/** 제목과 뒤로 가는 화살표 */
function BackTitle({ title, to }) {
  return (
    <div className="back-title">
      <h2>{title}</h2>
      <Link to={to} aria-label="뒤로 가기"><Icon name="arrow" size={26} /></Link>
    </div>
  )
}

export default BackTitle
