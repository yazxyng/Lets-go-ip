// 스크랩한 면접 팁은 이 기기에만 남는다.
const SAVED_KEY = 'lets-go-ip-saved-tips'

export function readSavedTips() {
  try {
    return JSON.parse(localStorage.getItem(SAVED_KEY)) ?? []
  } catch {
    return []
  }
}

export const saveTips = (ids) => localStorage.setItem(SAVED_KEY, JSON.stringify(ids))
