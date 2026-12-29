/** 한국 시간으로 오늘. 예: 2026-12-29 */
export const today = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(new Date())

export function dDay(deadline) {
  const days = Math.round((Date.parse(deadline) - Date.parse(today())) / 86400000)
  if (days < 0) return '마감'
  return days === 0 ? 'D-DAY' : `D-${days}`
}

/** 만 나이 */
export function age(birthDate) {
  const now = today()
  const years = Number(now.slice(0, 4)) - Number(birthDate.slice(0, 4))
  return now.slice(5) < birthDate.slice(5) ? years - 1 : years
}
