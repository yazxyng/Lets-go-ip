import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from './api.js'

/** 전체 일정과, 카드를 완료하거나 취소하는 함수. 바꾸면 일정이 다시 짜이므로 새로 불러온다. */
export function usePlans() {
  const { onError } = useOutletContext()
  const [plans, setPlans] = useState(null)

  useEffect(() => {
    request('GET', '/plans').then(setPlans).catch(onError)
  }, [onError])

  const toggle = async (card) => {
    try {
      await request(card.done ? 'DELETE' : 'PUT', `/cards/${card.id}/completion`)
      setPlans(await request('GET', '/plans'))
      return true
    } catch (e) {
      onError(e)
      return false
    }
  }

  return { plans, toggle }
}

/** 일정에 있는 카드를 날짜와 함께 순서대로 늘어놓는다. */
export const cardsOf = (plans) => plans.days.flatMap(({ date, bundles }) =>
  bundles.flatMap((bundle) => bundle.cards.map((card) => ({ ...card, date }))))
