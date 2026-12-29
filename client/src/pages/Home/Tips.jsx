import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import Icon from '../../components/Icon/Icon.jsx'
import { today } from '../../date.js'

const CATEGORIES = { PREPARE: '미리 준비하기', ANSWER: '답변하기', ATTITUDE: '말하기와 태도', TODAY: '면접 당일' }
const COUNT = 3
// 저장한 팁은 이 기기에만 남는다.
const SAVED_KEY = 'lets-go-ip-saved-tips'

function readSaved() {
  try {
    return JSON.parse(localStorage.getItem(SAVED_KEY)) ?? []
  } catch {
    return []
  }
}

/** 저장한 팁을 먼저, 나머지는 날마다 다른 팁부터 보여준다. */
function arrange(tips, saved) {
  const start = ((Date.parse(today()) / 86400000) * COUNT) % (tips.length || 1)
  const rotated = [...tips.slice(start), ...tips.slice(0, start)]
  return [...rotated.filter((tip) => saved.includes(tip.id)), ...rotated.filter((tip) => !saved.includes(tip.id))]
}

function Tips() {
  const { onError } = useOutletContext()
  const [tips, setTips] = useState([])
  const [saved, setSaved] = useState(readSaved)
  const [openId, setOpenId] = useState(null)
  const [showAll, setShowAll] = useState(false)

  useEffect(() => {
    request('GET', '/interview-tips').then((data) => setTips(arrange(data, readSaved()))).catch(onError)
  }, [onError])

  const toggleSaved = (id) => {
    const next = saved.includes(id) ? saved.filter((savedId) => savedId !== id) : [...saved, id]
    setSaved(next)
    localStorage.setItem(SAVED_KEY, JSON.stringify(next))
  }

  if (!tips.length) return null

  return (
    <section className="card">
      <div className="home-title">
        <h2>면접 꿀 TIP</h2>
        <button type="button" className={showAll ? 'home-more open' : 'home-more'} aria-expanded={showAll}
          aria-label="면접 꿀 TIP 모두 보기" onClick={() => setShowAll(!showAll)}>
          <Icon name="arrow" size={26} />
        </button>
      </div>
      <ul className="home-tips">
        {(showAll ? tips : tips.slice(0, COUNT)).map((tip) => (
          <li key={tip.id}>
            <button type="button" className="home-tip" aria-expanded={openId === tip.id}
              onClick={() => setOpenId(openId === tip.id ? null : tip.id)}>
              <strong>{tip.title}</strong>
              <span>{CATEGORIES[tip.category]}</span>
              {openId === tip.id && <p>{tip.content}</p>}
            </button>
            <button type="button" className="home-bookmark" aria-pressed={saved.includes(tip.id)} aria-label={`${tip.title} 저장`}
              onClick={() => toggleSaved(tip.id)}>
              <Icon name={saved.includes(tip.id) ? 'bookmark-on' : 'bookmark'} size={32} />
            </button>
          </li>
        ))}
      </ul>
    </section>
  )
}

export default Tips
