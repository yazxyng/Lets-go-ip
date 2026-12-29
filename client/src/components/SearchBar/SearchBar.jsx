import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Icon from '../Icon/Icon.jsx'
import './SearchBar.css'

/** closable이면 처음 검색 화면으로 돌아가는 X를 보여준다. */
function SearchBar({ initialKeyword = '', closable = false }) {
  const navigate = useNavigate()
  const [keyword, setKeyword] = useState(initialKeyword)

  const search = (event) => {
    event.preventDefault()
    if (keyword.trim()) navigate(`/search?q=${encodeURIComponent(keyword.trim())}`)
  }

  return (
    <form className="search-bar" role="search" onSubmit={search}>
      <button aria-label="검색"><Icon name="search" size={32} /></button>
      <input aria-label="학교 이름이나 학과" placeholder="궁금한 고등학교가 있어?" enterKeyHint="search" value={keyword}
        onChange={(e) => setKeyword(e.target.value)} />
      {closable && <Link to="/search" aria-label="검색 지우기"><Icon name="close" size={28} /></Link>}
    </form>
  )
}

export default SearchBar
