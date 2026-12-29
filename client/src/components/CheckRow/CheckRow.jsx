import { useState } from 'react'
import Icon from '../Icon/Icon.jsx'
import './CheckRow.css'

/** 누르면 완료하거나 취소하는 한 줄 */
function CheckRow({ card, onToggle }) {
  const [sending, setSending] = useState(false)

  const toggle = async () => {
    setSending(true)
    await onToggle(card)
    setSending(false)
  }

  return (
    <button type="button" role="checkbox" aria-checked={card.done} className="check-row" disabled={sending} onClick={toggle}>
      <span className="check-row-box">{card.done && <Icon name="check" size={14} />}</span>
      {card.title}
    </button>
  )
}

export default CheckRow
