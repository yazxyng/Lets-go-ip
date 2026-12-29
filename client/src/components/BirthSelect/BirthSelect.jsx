import { lastDay, MIN_AGE } from '../../date.js'
import ArrowIcon from '../ArrowIcon.jsx'
import './BirthSelect.css'

const LAST_YEAR = new Date().getFullYear() - MIN_AGE
const YEARS = Array.from({ length: 80 }, (_, i) => String(LAST_YEAR - i))
const twoDigits = (count) => Array.from({ length: count }, (_, i) => String(i + 1).padStart(2, '0'))

/** 생년월일. value는 { year, month, day }이고, 바뀐 값만 onChange(이름, 값)으로 알려준다. */
function BirthSelect({ id, value, onChange, describedBy }) {
  const select = (name, label, empty, options, props) => (
    <span className="birth-select">
      <select aria-label={label} aria-describedby={describedBy} value={value[name]}
        onChange={(e) => onChange(name, e.target.value)} {...props}>
        <option value="" disabled>{empty}</option>
        {options.map((option) => <option key={option}>{option}</option>)}
      </select>
      <ArrowIcon />
    </span>
  )

  return (
    <div className="birth">
      {select('year', '태어난 해', '년도', YEARS, { id })}
      {select('month', '태어난 달', '월', twoDigits(12))}
      {select('day', '태어난 날', '일', twoDigits(lastDay(value)))}
    </div>
  )
}

export default BirthSelect
