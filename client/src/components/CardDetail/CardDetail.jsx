import { useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import '../../styles/card.css'
import './CardDetail.css'

const MAX_LENGTH = 2000

// 앞에서 적은 글을 재료로 쓰는 카드. { 카드 id: 보여줄 카드 id들 } 카드 내용은 서버의 cards.json에 있다.
const SOURCES = {
  17: [6, 8],
  18: [17],
  19: [16],
  20: [12, 13, 15],
  22: [6],
  23: [19],
  25: [20],
  26: [18, 20, 22, 25],
  27: [16, 19, 23],
  28: [18],
  31: [18, 20],
  36: [3, 10],
}

/** 카드를 눌렀을 때 나오는 설명과 글 쓰는 칸 */
function CardDetail({ card, onToggle }) {
  const { notes, drafts, setDraft, saveNote, notify } = useOutletContext()
  const [sending, setSending] = useState(false)

  const saved = notes?.find((note) => note.cardId === card.id)?.text ?? ''
  const text = drafts[card.id] ?? saved
  const changed = text !== saved
  const sources = (notes ?? []).filter((note) => SOURCES[card.id]?.includes(note.cardId))

  const save = async () => {
    setSending(true)
    if (await saveNote(card, text)) notify(text.trim() ? '재료함에 저장했어요.' : '적은 글을 지웠어요.')
    setSending(false)
  }

  /** 적던 글이 있으면 먼저 저장한다. 저장하지 못했으면 완료하지 않는다. */
  const finish = async () => {
    setSending(true)
    if (!changed || (await saveNote(card, text))) await onToggle(card)
    setSending(false)
  }

  return (
    <div className="detail">
      <p>이만큼이면 충분해요: {card.doneCriteria}</p>
      {card.tip && <p className="detail-tip">TIP. {card.tip}</p>}

      {sources.map((note) => (
        <div key={note.cardId} className="detail-source">
          <strong>전에 적은 글 · {note.cardTitle}</strong>
          <p>{note.text}</p>
          <button type="button" className="pill on" disabled={text.includes(note.text)}
            onClick={() => setDraft(card.id, (text.trim() ? `${text}\n${note.text}` : note.text).slice(0, MAX_LENGTH))}>
            가져와서 쓰기
          </button>
        </div>
      ))}

      <textarea className="writing" rows={3} maxLength={MAX_LENGTH} aria-label={`${card.title} 적기`} disabled={!notes}
        placeholder="떠오르는 대로 짧게 적어보세요" value={text} onChange={(e) => setDraft(card.id, e.target.value)} />
      <div className="detail-buttons">
        {!card.done && <button type="button" className="pill on" disabled={sending} onClick={finish}>다 했어요</button>}
        <button type="button" className="pill" disabled={sending || !changed} onClick={save}>{changed || !saved ? '저장하기' : '저장됨'}</button>
      </div>
    </div>
  )
}

export default CardDetail
