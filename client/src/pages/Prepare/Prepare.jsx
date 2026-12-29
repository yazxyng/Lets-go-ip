import { Link } from 'react-router-dom'
import Icon from '../../components/Icon/Icon.jsx'
import './Prepare.css'

const FOLDERS = [
  { to: '/prepare/application', title: '원서 준비 하러 가기' },
  { to: '/prepare/interview', title: '면접 준비 하러 가기' },
]

function Prepare() {
  return (
    <div className="prepare">
      {FOLDERS.map(({ to, title }) => (
        <Link key={to} to={to} className="prepare-folder">
          <span className="prepare-front">
            {title}
            <Icon name="go" size={36} />
          </span>
        </Link>
      ))}
    </div>
  )
}

export default Prepare
