import BackTitle from '../../components/BackTitle/BackTitle.jsx'
import '../../styles/card.css'
import './Contact.css'

const EMAILS = ['S2643@e-mirim.hs.kr', 'D2606@e-mirim.hs.kr', 'D2632@e-mirim.hs.kr']

/** 전형 정보 오류 제보와 문의를 받는 이메일 */
function Contact() {
  return (
    <section className="card">
      <BackTitle title="전형 정보 오류 제보 / 문의" to="/my" />
      <address className="contact-emails">
        {EMAILS.map((email) => <a key={email} href={`mailto:${email}`}>{email}</a>)}
      </address>
      <p className="contact-guide">위 이메일 주소로 메일 보내주세요!</p>
    </section>
  )
}

export default Contact
