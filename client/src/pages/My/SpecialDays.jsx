import { useCallback, useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import ArrowIcon from '../../components/ArrowIcon.jsx'
import { today } from '../../date.js'

const DAY = 86400000
const LOADS = [
  { dailyCards: 0, label: '카드 잠시 쉬어가기 (0장)' },
  { dailyCards: 1, label: '최소한만 유지하기 (1장)' },
]
const EMPTY = { name: '', startDate: '', endDate: '', dailyCards: 0 }

const dots = (date) => date.replaceAll('-', '.')
const periodText = ({ startDate, endDate }) => (startDate === endDate ? dots(startDate) : `${dots(startDate)}~${dots(endDate)}`)

/** 특수 일정에 들어 있지 않은 쉬는 날을 이어진 날짜끼리 묶는다. 이름을 적기 전에 등록한 날도 보고 지울 수 있게 한다. */
function restPeriods(busyDays, periods) {
  const rests = []
  for (const date of busyDays) {
    if (date < today() || periods.some(({ startDate, endDate }) => startDate <= date && date <= endDate)) continue
    const last = rests.at(-1)
    if (last && Date.parse(date) - Date.parse(last.endDate) === DAY) last.endDate = date
    else rests.push({ name: '쉬는 날', startDate: date, endDate: date, dailyCards: 0 })
  }
  return rests
}

async function fetchPeriods() {
  const [periods, plans] = await Promise.all([request('GET', '/special-periods'), request('GET', '/plans')])
  return [...periods, ...restPeriods(plans.busyDays, periods)].sort((a, b) => a.startDate.localeCompare(b.startDate))
}

/** 시험 기간처럼 카드를 쉬거나 하루 한 장만 하는 날. 바뀌면 onChange를 부른다. */
function SpecialDays({ deadline, onChange }) {
  const { notify, onError } = useOutletContext()
  const [periods, setPeriods] = useState([])
  const [open, setOpen] = useState(false)
  const [choosing, setChoosing] = useState(false)
  const [sending, setSending] = useState(false)
  const [form, setForm] = useState(EMPTY)
  const { name, startDate, endDate, dailyCards } = form

  const load = useCallback(() => fetchPeriods().then(setPeriods), [])
  useEffect(() => {
    load().catch(onError)
  }, [load, onError])

  const send = async (method, path, body, message) => {
    setSending(true)
    try {
      await request(method, path, body)
      if (method === 'POST') {
        setForm(EMPTY)
        setChoosing(false)
      }
      notify(message)
      onChange()
      await load()
    } catch (e) {
      onError(e)
    }
    setSending(false)
  }

  const add = (event) => {
    event.preventDefault()
    if (!name.trim()) {
      notify('일정 이름을 적어주세요.')
    } else if (!startDate || !endDate) {
      setChoosing(true)
      notify('시작하는 날과 끝나는 날을 골라주세요.')
    } else {
      send('POST', '/special-periods', form, '특수 일정에 맞춰 일정을 다시 짰어요.')
    }
  }

  const remove = (period) => send('DELETE', period.id
    ? `/special-periods/${period.id}`
    : `/busy-days?from=${period.startDate}&to=${period.endDate}`, undefined, '특수 일정을 지웠어요.')

  return (
    <>
      <div className="my-setting">
        <span>특수 일정 등록</span>
        <button type="button" className={open ? 'my-pill my-period open' : 'my-pill my-period'} aria-expanded={open}
          onClick={() => setOpen(!open)}>
          <span>{periods[0]?.name ?? '등록하기'}</span><ArrowIcon />
        </button>
      </div>
      {open && periods.map((period) => (
        <div key={period.id ?? period.startDate} className="my-day">
          <div>
            <strong>{period.name}</strong>
            <p>{periodText(period)} · {period.dailyCards ? '하루 1장' : '쉬어가기'}</p>
          </div>
          <button type="button" className="my-pill" aria-label={`${period.name} 지우기`} disabled={sending}
            onClick={() => remove(period)}>
            지우기
          </button>
        </div>
      ))}
      {open && (
        <form className="my-days" onSubmit={add} noValidate>
          <div className="my-days-row">
            <label htmlFor="special-name">일정 이름:</label>
            <input id="special-name" className="my-days-pill" placeholder="예) 시험 기간" maxLength={20} value={name}
              onChange={(e) => setForm({ ...form, name: e.target.value })} />
          </div>
          <div className="my-days-row">
            <span>기간 선택:</span>
            <button type="button" className={choosing ? 'my-days-pill my-period open' : 'my-days-pill my-period'}
              aria-expanded={choosing} onClick={() => setChoosing(!choosing)}>
              {startDate && endDate ? periodText(form) : '날짜 고르기'}<ArrowIcon />
            </button>
          </div>
          {choosing && (
            <div className="my-dates">
              <input type="date" aria-label="시작하는 날" min={today()} max={deadline} value={startDate}
                onChange={({ target: { value } }) => setForm({ ...form, startDate: value, endDate: endDate < value ? value : endDate })} />
              ~
              <input type="date" aria-label="끝나는 날" min={startDate || today()} max={deadline} value={endDate}
                onChange={(e) => setForm({ ...form, endDate: e.target.value })} />
            </div>
          )}
          <div className="my-days-row top" role="radiogroup" aria-labelledby="special-load">
            <span id="special-load">부담 조절:</span>
            <div>
              {LOADS.map((load) => (
                <label key={load.dailyCards} className="my-load">
                  <input type="radio" name="special-load" checked={dailyCards === load.dailyCards}
                    onChange={() => setForm({ ...form, dailyCards: load.dailyCards })} />
                  {load.label}
                </label>
              ))}
            </div>
          </div>
          <button className="my-days-pill my-days-add" disabled={sending}>등록하기</button>
        </form>
      )}
    </>
  )
}

export default SpecialDays
