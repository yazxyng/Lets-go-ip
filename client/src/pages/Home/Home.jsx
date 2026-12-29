import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import MyCard from '../../components/MyCard/MyCard.jsx'
import Tips from '../../components/Tips/Tips.jsx'
import SearchBar from '../../components/SearchBar/SearchBar.jsx'
import '../../styles/card.css'
import './Home.css'
import Progress from './Progress.jsx'
import TodayPlan from './TodayPlan.jsx'

async function fetchPlans(condition) {
  const [today, summary, all] = await Promise.all([
    request('GET', `/plans/today?condition=${condition}`),
    request('GET', '/plans/summary'),
    request('GET', '/plans'),
  ])
  return { condition, today, summary, all }
}

function Home() {
  const { user, photo, onError } = useOutletContext()
  const [plans, setPlans] = useState(null)

  useEffect(() => {
    fetchPlans('NORMAL').then(setPlans).catch(onError)
  }, [onError])

  const changeCondition = (condition) => fetchPlans(condition).then(setPlans).catch(onError)

  /** 완료하거나 취소하면 일정이 다시 짜이므로 새로 불러온다. */
  const toggle = async (card) => {
    try {
      await request(card.done ? 'DELETE' : 'PUT', `/cards/${card.id}/completion`)
      setPlans(await fetchPlans(plans.condition))
    } catch (e) {
      onError(e)
    }
  }

  return (
    <>
      <SearchBar />
      {user && <MyCard user={user} photo={photo} summary={plans?.summary} to="/my" icon="arrow" label="마이페이지 보기" />}
      {plans && <TodayPlan today={plans.today} condition={plans.condition} onChangeCondition={changeCondition} onToggle={toggle} />}
      {plans && <Progress preparation={plans.summary.application} days={plans.all.days} onToggle={toggle} />}
      <Tips />
    </>
  )
}

export default Home
