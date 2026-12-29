import { Link } from 'react-router-dom'
import { age } from '../../date.js'
import Icon from '../Icon/Icon.jsx'
import Photo from '../Photo/Photo.jsx'
import './MyCard.css'

const TYPES = { MEISTER: '마이스터고', SPECIALIZED: '특성화고' }
const STAGES = { BEFORE_START: '아직 시작 전', EXPLORING: '탐색 중' }
const STARS = [1, 2, 3, 4, 5]

/** 홈과 마이페이지의 내 정보. 오른쪽 위 아이콘을 누르면 to 화면으로 간다. */
function MyCard({ user, photo, summary, to, icon, label }) {
  const goal = [user.school?.name ?? TYPES[user.schoolType], user.department].filter(Boolean).join(' / ')

  return (
    <section className="card">
      <div className="my-card-title">
        <h2>마이</h2>
        <Link to={to} aria-label={label}><Icon name={icon} size={26} /></Link>
      </div>
      <div className="my-card">
        <Photo image={photo} />
        <div>
          {user.region && <p className="my-card-region">{user.region}</p>}
          <p className="my-card-name">{user.name ?? user.loginId} {user.birthDate && <span>{age(user.birthDate)}살</span>}</p>
          {goal && <p className="my-card-goal">{goal}</p>}
          <div className="my-card-stars" role="img" aria-label="필수 카드를 해낸 만큼 채워지는 별">
            {STARS.map((star) => (
              <span key={star} className={star <= summary?.stars ? 'on' : ''}><Icon name="star" size={24} /></span>
            ))}
          </div>
          <p className="my-card-stage">현재 : {STAGES[user.stage]}{summary?.specialPeriod && ` (${summary.specialPeriod})`}</p>
        </div>
      </div>
    </section>
  )
}

export default MyCard
