/** 모양은 styles/common.css의 .check */
function CheckIcon({ on }) {
  return (
    <svg className={on ? 'check on' : 'check'} viewBox="0 0 18 18" aria-hidden="true">
      <path d="M5.5 9.2l2.4 2.4 4.6-4.8" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

export default CheckIcon
