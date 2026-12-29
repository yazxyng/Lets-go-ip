import { useSearchParams } from 'react-router-dom'
import SearchBar from '../../components/SearchBar/SearchBar.jsx'
import '../../styles/card.css'
import { FIELDS } from './fields.js'
import FieldList from './FieldList.jsx'
import Results from './Results.jsx'
import './Search.css'

/** 주소로 화면이 정해진다. /search 분야별 찾기, ?q= 검색, ?field= 분야, ?school= 학교 하나 */
function Search() {
  const [params] = useSearchParams()
  const keyword = params.get('q')
  const field = params.get('field')
  const schoolId = params.get('school')
  const query = params.toString()

  return (
    <>
      <SearchBar key={`bar-${query}`} initialKeyword={keyword ?? ''} closable={Boolean(query)} />
      {keyword || field || schoolId ? (
        <Results key={`results-${query}`} keyword={keyword} field={field} schoolId={schoolId}
          title={FIELDS.find(({ code }) => code === field)?.label ?? '검색 결과'} />
      ) : (
        <FieldList />
      )}
    </>
  )
}

export default Search
