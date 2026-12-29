import { Link } from 'react-router-dom'
import Icon from '../../components/Icon/Icon.jsx'

const TYPES = { MEISTER: '마이스터고', SPECIALIZED: '특성화고' }
const TAG_COUNT = 3

/** 학교가 하나일 때만 홈페이지 주소가 있다. 그때는 학과를 모두 보여주고 큰 버튼을 붙인다. */
function SchoolCard({ school, saved, onToggleSaved }) {
  const { homepage, departments } = school
  const tags = homepage ? departments : departments.slice(0, TAG_COUNT)
  const rest = departments.length - tags.length
  const place = school.address.split(' ').slice(0, 2).join(' ')

  return (
    <article className="search-school">
      {/* 학교 사진이 생기면 이 자리에 넣는다. */}
      <div className="search-photo">
        <Icon name="school" size={64} />
        <button type="button" aria-pressed={saved} aria-label={`${school.name} 저장`} onClick={onToggleSaved}>
          <Icon name={saved ? 'bookmark-on' : 'bookmark'} size={36} />
        </button>
      </div>
      <h3>{homepage ? school.name : <Link to={`/search?school=${school.id}`}>{school.name}</Link>}</h3>
      <p>{place} · {TYPES[school.type]}</p>
      <ul className="search-tags">
        {tags.map((name) => <li key={name}>{name}</li>)}
        {rest > 0 && <li>+{rest}</li>}
      </ul>
      {homepage && (
        <a className="big-button yellow search-homepage" href={homepage} target="_blank" rel="noreferrer">학교 정보 확인하러 가기</a>
      )}
    </article>
  )
}

export default SchoolCard
