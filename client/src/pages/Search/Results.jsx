import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import SchoolCard from './SchoolCard.jsx'

const SIZE = 20

function Results({ keyword, field, schoolId, title }) {
  const { onError } = useOutletContext()
  const [result, setResult] = useState(null)
  const [savedIds, setSavedIds] = useState([])
  const [message, setMessage] = useState('찾고 있어요.')
  const [loadingMore, setLoadingMore] = useState(false)

  const find = (page) => {
    const params = new URLSearchParams({ page, size: SIZE })
    if (keyword) params.set('keyword', keyword)
    if (field) params.set('field', field)
    return request('GET', `/schools?${params}`)
  }

  // 검색어가 바뀌면 key 때문에 새로 만들어지므로 처음 한 번만 불러온다.
  useEffect(() => {
    let ignore = false
    const load = async () => {
      try {
        let found = schoolId ? { totalCount: 1, schools: [{ id: schoolId }] } : await find(0)
        // 학교가 하나면 홈페이지 주소까지 있는 상세 정보로 바꾼다.
        if (found.schools.length === 1) {
          found = { ...found, schools: [await request('GET', `/schools/${encodeURIComponent(found.schools[0].id)}`)] }
        }
        if (!ignore) setResult(found)
      } catch (e) {
        if (ignore) return
        setMessage('학교를 불러오지 못했어요.')
        onError(e)
      }
    }
    load()
    request('GET', '/saved-schools')
      .then((saved) => !ignore && setSavedIds(saved.map(({ school }) => school.id)))
      .catch((e) => !ignore && onError(e))
    return () => {
      ignore = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const loadMore = async () => {
    setLoadingMore(true)
    try {
      const more = await find(result.schools.length / SIZE)
      setResult({ ...result, schools: [...result.schools, ...more.schools] })
    } catch (e) {
      onError(e)
    }
    setLoadingMore(false)
  }

  const toggleSaved = async (id) => {
    const saved = savedIds.includes(id)
    try {
      await request(saved ? 'DELETE' : 'PUT', `/saved-schools/${id}`)
      setSavedIds((ids) => (saved ? ids.filter((savedId) => savedId !== id) : [...ids, id]))
    } catch (e) {
      onError(e)
    }
  }

  return (
    <section className="card outlined search-card">
      <div className="search-title">
        <h2>{title}</h2>
        {result && <span>{result.totalCount}개 학교</span>}
      </div>
      {!result && <p className="search-message" role="status">{message}</p>}
      {result?.totalCount === 0 && <p className="search-message">찾는 학교가 없어요. 이름을 조금만 적어보세요.</p>}
      <div className="search-schools">
        {result?.schools.map((school) => (
          <SchoolCard key={school.id} school={school} saved={savedIds.includes(school.id)} onToggleSaved={() => toggleSaved(school.id)} />
        ))}
      </div>
      {result && result.schools.length < result.totalCount && (
        <button type="button" className="pill search-more" disabled={loadingMore} onClick={loadMore}>
          {loadingMore ? '불러오고 있어요' : '더 보기'}
        </button>
      )}
    </section>
  )
}

export default Results
