import { useCallback, useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import ArrowIcon from '../../components/ArrowIcon.jsx'
import { today } from '../../date.js'

const DAY = 86400000

/** 이어진 날짜끼리 묶는다. 이미 끝난 기간은 뺀다. */
function toPeriods(dates) {
  const periods = []
  for (const date of dates) {
    const last = periods.at(-1)
    if (last && Date.parse(date) - Date.parse(last.to) === DAY) last.to = date
    else periods.push({ from: date, to: date })
  }
  return periods.filter(({ to }) => to >= today())
}

const dots = (date) => date.replaceAll('-', '.')
const periodText = ({ from, to }) => (from === to ? dots(from) : `${dots(from)}~${dots(to)}`)

/** 시험 기간처럼 카드를 비우는 날. 서버에는 쉬는 날로 저장한다. */
function SpecialDays({ deadline }) {
  const { notify, onError } = useOutletContext()
  const [periods, setPeriods] = useState([])
  const [open, setOpen] = useState(false)
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')

  const load = useCallback(() => request('GET', '/plans').then((plans) => setPeriods(toPeriods(plans.busyDays))), [])
  useEffect(() => {
    load().catch(onError)
  }, [load, onError])

  const send = async (method, period, message) => {
    try {
      await request(method, `/busy-days?from=${period.from}&to=${period.to}`)
      await load()
      notify(message)
      return true
    } catch (e) {
      onError(e)
      return false
    }
  }

  const add = async (event) => {
    event.preventDefault()
    if (!from || !to) {
      notify('시작하는 날과 끝나는 날을 골라주세요.')
      return
    }
    if (await send('PUT', { from, to }, '그날은 비우고 일정을 다시 짰어요.')) {
      setFrom('')
      setTo('')
    }
  }

  return (
    <>
      <div className="my-setting">
        <span>특수 일정 등록</span>
        <button type="button" className={open ? 'my-pill my-period open' : 'my-pill my-period'} aria-expanded={open}
          onClick={() => setOpen(!open)}>
          {periods.length ? periodText(periods[0]) : '등록하기'}<ArrowIcon />
        </button>
      </div>
      {open && (
        <form className="my-days" onSubmit={add} noValidate>
          <p>시험처럼 바쁜 날을 넣으면 그날은 카드를 비워둘게요.</p>
          {periods.map((period) => (
            <div key={period.from} className="my-day">
              {periodText(period)}
              <button type="button" className="my-pill" aria-label={`${periodText(period)} 지우기`}
                onClick={() => send('DELETE', period, '특수 일정을 지웠어요.')}>
                지우기
              </button>
            </div>
          ))}
          <div className="my-dates">
            <input type="date" aria-label="시작하는 날" min={today()} max={deadline} value={from}
              onChange={(e) => { setFrom(e.target.value); if (!to || to < e.target.value) setTo(e.target.value) }} />
            ~
            <input type="date" aria-label="끝나는 날" min={from || today()} max={deadline} value={to}
              onChange={(e) => setTo(e.target.value)} />
          </div>
          <button className="my-pill on">등록하기</button>
        </form>
      )}
    </>
  )
}

export default SpecialDays
