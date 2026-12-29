import { Link } from 'react-router-dom'
import Icon from '../../components/Icon/Icon.jsx'
import { FIELDS } from './fields.js'

function FieldList() {
  return (
    <section className="card outlined search-card">
      <h2 className="search-title">분야별 카드 찾기</h2>
      <div className="search-fields">
        {FIELDS.map(({ code, label, color }) => (
          <Link key={code} to={`/search?field=${code}`} className={`search-field ${color}`}>
            <Icon name={`field-${code.toLowerCase()}`} size={36} />
            {label}
          </Link>
        ))}
      </div>
    </section>
  )
}

export default FieldList
