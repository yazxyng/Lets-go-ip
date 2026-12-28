import logo from '../../img/lets-go-ip-logo.png'
import './Logo.css'

function Logo() {
  return (
    <div className="logo">
      <img src={logo} alt="렛츠 GO!입" width="796" height="478" />
      <p>원하는 학교로, 치트키 쓰고 GO!</p>
    </div>
  )
}

export default Logo
