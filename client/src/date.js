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

/** 가입할 수 있는 만 나이 */
export const MIN_AGE = 14

/** 그 달의 마지막 날. 아직 달을 고르지 않았으면 31 */
export function lastDay({ year, month }) {
  return month ? new Date(Number(year) || 2000, Number(month), 0).getDate() : 31
}

/** 생년월일의 한 칸을 바꾼다. 2월 31일처럼 없는 날짜가 되면 날을 다시 고르게 한다. */
export function changeBirth(form, name, value) {
  const next = { ...form, [name]: value }
  if (Number(next.day) > lastDay(next)) next.day = ''
  return next
}

export function isTooYoung({ year, month, day }) {
  return new Date(Number(year) + MIN_AGE, month - 1, day) > new Date()
}
