import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import ArrowIcon from '../../components/ArrowIcon.jsx'
import BackTitle from '../../components/BackTitle/BackTitle.jsx'
import '../../styles/card.css'
import './Faq.css'

function Faq() {
  const { onError } = useOutletContext()
  const [faqs, setFaqs] = useState([])
  const [openId, setOpenId] = useState(null)

  useEffect(() => {
    request('GET', '/faqs').then(setFaqs).catch(onError)
  }, [onError])

  return (
    <section className="card">
      <BackTitle title="자주 묻는 질문 (FAQ)" to="/my" />
      {faqs.map(({ id, question, answer }) => (
        <div key={id}>
          <button type="button" className={openId === id ? 'faq-question open' : 'faq-question'} aria-expanded={openId === id}
            onClick={() => setOpenId(openId === id ? null : id)}>
            {question}<ArrowIcon />
          </button>
          {openId === id && <p className="faq-answer">{answer}</p>}
        </div>
      ))}
    </section>
  )
}

export default Faq
