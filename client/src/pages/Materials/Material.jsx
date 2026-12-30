import { useState } from 'react'
import { useOutletContext } from 'react-router-dom'

/** 재료 하나. note가 있으면 여기에서 바로 고칠 수 있다. */
function Material({ title, text, note }) {
  const { saveNote, notify } = useOutletContext()
  const [draft, setDraft] = useState(null)
  const [sending, setSending] = useState(false)

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(text)
      notify('글을 복사했어요.')
    } catch {
      notify('복사하지 못했어요. 글을 길게 눌러 복사해주세요.')
    }
  }

  const save = async () => {
    setSending(true)
    const card = { id: note.cardId, track: note.track, title: note.cardTitle }
    if (await saveNote(card, draft)) {
      notify(draft.trim() ? '글을 고쳤어요.' : '적은 글을 지웠어요.')
      setDraft(null)
    }
    setSending(false)
  }

  return (
    <article className="materials-item">
      <h3>{title}</h3>
      {draft === null ? <p>{text}</p> : (
        <textarea className="writing" rows={4} maxLength={2000} aria-label={`${title} 고치기`} value={draft}
          onChange={(e) => setDraft(e.target.value)} />
      )}
      <div className="materials-buttons">
        {draft === null ? (
          <>
            <button type="button" className="pill on" onClick={copy}>복사하기</button>
            {note && <button type="button" className="pill" onClick={() => setDraft(text)}>고치기</button>}
          </>
        ) : (
          <>
            <button type="button" className="pill on" disabled={sending || draft === text} onClick={save}>저장하기</button>
            <button type="button" className="pill" disabled={sending} onClick={() => setDraft(null)}>그만두기</button>
          </>
        )}
      </div>
    </article>
  )
}

export default Material
