import { useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import SpecialDays from './SpecialDays.jsx'

const STAGES = [
  { value: 'BEFORE_START', label: '아직 시작 전' },
  { value: 'EXPLORING', label: '탐색 중' },
]
const CARDS = [1, 2]
const MORE_CARDS = [3, 4, 5]

/** 내 플랜 관리. 누르면 바로 저장한다. */
function PlanSetting({ onChangePeriod }) {
  const { user, setUser, notify, onError } = useOutletContext()
  const [saving, setSaving] = useState(false)

  const save = async (change, message) => {
    setSaving(true)
    try {
      setUser(await request('PUT', '/users/me/plan-setting', { stage: user.stage, dailyCards: user.dailyCards, ...change }))
      notify(message)
    } catch (e) {
      onError(e)
    }
    setSaving(false)
  }
  const saveCards = (dailyCards) => save({ dailyCards }, `하루 ${dailyCards}장에 맞춰 일정을 다시 짰어요.`)

  const pill = (key, on, label, onClick) => (
    <button key={key} type="button" className={on ? 'my-pill on' : 'my-pill'} aria-pressed={on} disabled={saving} onClick={onClick}>
      {label}
    </button>
  )
  const custom = MORE_CARDS.includes(user.dailyCards)

  return (
    <section className="card">
      <h2>내 플랜 관리</h2>
      <div className="my-setting">
        <span>현재 준비 상태</span>
        {STAGES.map(({ value, label }) => pill(value, user.stage === value, label,
          () => save({ stage: value }, `준비 상태를 '${label}'으로 바꿨어요.`)))}
      </div>
      <div className="my-setting">
        <span>하루 권장 카드 수</span>
        {CARDS.map((count) => pill(count, user.dailyCards === count, `${count}장`, () => saveCards(count)))}
        <select className={custom ? 'my-pill on' : 'my-pill'} aria-label="하루 카드 수 직접 설정" disabled={saving}
          value={custom ? user.dailyCards : ''} onChange={(e) => saveCards(Number(e.target.value))}>
          <option value="" disabled>직접 설정</option>
          {MORE_CARDS.map((count) => <option key={count} value={count}>{count}장</option>)}
        </select>
      </div>
      <SpecialDays deadline={user.deadline} onChange={onChangePeriod} />
    </section>
  )
}

export default PlanSetting
