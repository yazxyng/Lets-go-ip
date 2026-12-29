import Icon from '../Icon/Icon.jsx'
import './Photo.css'

/** 프로필 사진. 사진이 없으면 사람 아이콘을 보여준다. image는 서버가 준 base64 JPEG */
function Photo({ image, large = false }) {
  return (
    <div className={large ? 'photo large' : 'photo'}>
      {image ? <img src={`data:image/jpeg;base64,${image}`} alt="내 프로필 사진" /> : <Icon name="my" size={large ? 84 : 64} />}
    </div>
  )
}

export default Photo
