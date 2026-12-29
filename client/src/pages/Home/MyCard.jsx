import Icon from '../../components/Icon/Icon.jsx'
import { age } from '../../date.js'
import CardTitle from './CardTitle.jsx'

const TYPES = { MEISTER: '마이스터고', SPECIALIZED: '특성화고' }

function MyCard({ user, summary }) {
  const goal = [user.school?.name ?? TYPES[user.schoolType], user.department].filter(Boolean).join(' / ')
  const doneCount = summary && summary.application.doneCount + summary.interview.doneCount

  return (
    <section className="card">
      <CardTitle title="마이" to="/my" />
      <div className="home-my">
        <div className="home-photo"><Icon name="my" size={64} /></div>
        <div>
          {user.region && <p className="home-region">{user.region}</p>}
          <p className="home-name">{user.name ?? user.loginId} {user.birthDate && <span>{age(user.birthDate)}살</span>}</p>
          {goal && <p className="home-goal">{goal}</p>}
          {summary && (
            <p className="home-state">{doneCount ? `지금까지 카드 ${doneCount}장을 해냈어요` : '첫 카드부터 가볍게 시작해요'}</p>
          )}
        </div>
      </div>
    </section>
  )
}

export default MyCard
