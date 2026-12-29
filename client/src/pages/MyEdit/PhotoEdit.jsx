import { useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../api.js'
import Icon from '../../components/Icon/Icon.jsx'
import Photo from '../../components/Photo/Photo.jsx'
import { shrinkPhoto } from '../../photo.js'

/** 프로필 사진 바꾸기. 저장하기를 누르지 않아도 고르면 바로 저장한다. */
function PhotoEdit() {
  const { photo, setPhoto, notify, onError } = useOutletContext()
  const [sending, setSending] = useState(false)

  const save = async (send, message) => {
    setSending(true)
    try {
      setPhoto(await send())
      notify(message)
    } catch (e) {
      onError(e)
    }
    setSending(false)
  }

  const choose = (event) => {
    const file = event.target.files[0]
    // 같은 사진을 다시 골라도 바뀐 것으로 알아차리게 한다.
    event.target.value = ''
    if (!file) return
    save(async () => {
      const image = await shrinkPhoto(file)
      await request('PUT', '/users/me/photo', { image })
      return image
    }, '사진을 바꿨어요.')
  }

  const remove = () => save(async () => {
    await request('DELETE', '/users/me/photo')
    return null
  }, '사진을 지웠어요.')

  return (
    <div className="edit-photo">
      <label>
        <Photo image={photo} large />
        <span className="edit-photo-icon"><Icon name="edit" size={26} /></span>
        <input type="file" accept="image/*" aria-label="프로필 사진 고르기" disabled={sending} onChange={choose} />
      </label>
      {photo && <button type="button" disabled={sending} onClick={remove}>사진 지우기</button>}
    </div>
  )
}

export default PhotoEdit
