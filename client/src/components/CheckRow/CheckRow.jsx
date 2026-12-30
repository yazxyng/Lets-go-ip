import { useState } from 'react'
import CardDetail from '../CardDetail/CardDetail.jsx'
import Icon from '../Icon/Icon.jsx'
import './CheckRow.css'

/** 카드 한 줄. 네모를 누르면 완료하거나 취소하고, 제목을 누르면 설명과 글 쓰는 칸이 열린다. children은 오른쪽 끝에 놓는다. */
function CheckRow({ card, onToggle, children }) {
  const [sending, setSending] = useState(false)
  const [open, setOpen] = useState(false)

  const toggle = async () => {
    setSending(true)
    await onToggle(card)
    setSending(false)
  }

  return (
    <div>
      <div className="check-row">
        <button type="button" role="checkbox" aria-checked={card.done} aria-label={`${card.title} 완료`} className="check-row-box"
          disabled={sending} onClick={toggle}>
          <span>{card.done && <Icon name="check" size={14} />}</span>
        </button>
        <button type="button" className={card.done ? 'check-row-title done' : 'check-row-title'} aria-expanded={open}
          onClick={() => setOpen(!open)}>
          {card.title}
        </button>
        {children}
      </div>
      {open && <div className="check-row-detail"><CardDetail card={card} onToggle={onToggle} /></div>}
    </div>
  )
}

export default CheckRow
