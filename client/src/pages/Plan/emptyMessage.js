/** 카드가 없는 날에 보여줄 말 */
export function emptyMessage(date, { today, deadline, busyDays }) {
  if (date > deadline) return '원서 접수가 끝난 뒤예요.'
  if (date < today) return '이날 완료한 카드는 없어요.'
  if (busyDays.includes(date)) return '쉬는 날이에요. 푹 쉬어요!'
  if (date === deadline) return '원서 접수를 마감하는 날이에요.'
  return '비어 있는 날이에요. 편하게 보내요!'
}
