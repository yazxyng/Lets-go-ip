import ArrowIcon from '../ArrowIcon.jsx'
import './RegionSelect.css'

const REGIONS = ['서울', '부산', '대구', '인천', '광주', '대전', '울산', '세종', '경기', '강원', '충북', '충남', '전북',
  '전남', '경북', '경남', '제주']

function RegionSelect({ id, value, onChange, describedBy }) {
  return (
    <div className="field-box region-select">
      <select id={id} className={value ? '' : 'empty'} value={value} aria-describedby={describedBy}
        onChange={(e) => onChange(e.target.value)}>
        <option value="" disabled>거주 지역을 선택해주세요</option>
        {REGIONS.map((region) => <option key={region}>{region}</option>)}
      </select>
      <ArrowIcon />
    </div>
  )
}

export default RegionSelect
