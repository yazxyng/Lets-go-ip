import { useCallback, useEffect, useState } from 'react'
import { getToken, request } from './api.js'

/**
 * 카드에 적은 글. AppLayout에서 한 번 불러와 모든 화면이 같이 쓴다.
 * notes는 불러오기 전에는 null이다. drafts는 저장하지 않은 글이고, 카드를 접었다 펴도 남아 있다.
 */
export function useNotes(onError) {
  const [notes, setNotes] = useState(null)
  const [drafts, setDrafts] = useState({})

  useEffect(() => {
    if (getToken()) request('GET', '/notes').then(setNotes).catch(onError)
  }, [onError])

  const setDraft = useCallback((cardId, text) => setDrafts((old) => ({ ...old, [cardId]: text })), [])

  /** 내용을 비워서 저장하면 지운다. 저장했으면 true를 준다. */
  const saveNote = useCallback(async (card, text) => {
    try {
      await request('PUT', `/cards/${card.id}/note`, { text })
    } catch (e) {
      onError(e)
      return false
    }
    setNotes((old) => {
      const others = old.filter((note) => note.cardId !== card.id)
      if (!text.trim()) return others
      return [...others, { cardId: card.id, track: card.track, cardTitle: card.title, text }].sort((a, b) => a.cardId - b.cardId)
    })
    setDraft(card.id, undefined)
    return true
  }, [onError, setDraft])

  return { notes, drafts, setDraft, saveNote }
}
