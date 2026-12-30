import { useEffect, useRef } from 'react'

/** 필수 약관. 내용을 바꾸면 서버에 저장하는 정보와 맞는지 함께 확인한다. */
function Terms({ onClose }) {
  const dialog = useRef(null)

  useEffect(() => {
    dialog.current.showModal()
  }, [])

  return (
    <dialog ref={dialog} className="terms" aria-labelledby="terms-title" onClose={onClose}>
      <h2 id="terms-title">개인정보 수집과 이용 동의</h2>
      <dl>
        <dt>받는 정보</dt>
        <dd>아이디, 비밀번호, 이름, 생년월일, 거주 지역, 이메일, 목표 학교와 원서 마감일. 원하면 프로필 사진과 앱에 적은 내용(카드에 쓴 글, 면접 답변, 특수 일정 등)</dd>
        <dt>쓰는 곳</dt>
        <dd>가입 확인, 로그인, 입시 준비 일정 만들기, 내 정보에 사진 보여주기, 적은 내용 다시 보여주기, 문의 답장</dd>
        <dt>보관하는 기간</dt>
        <dd>탈퇴할 때까지 보관하고, 탈퇴하면 바로 지워요.</dd>
        <dt>보관하는 곳</dt>
        <dd>싱가포르에 있는 Render와 Neon 서버</dd>
      </dl>
      <p>동의하지 않아도 되지만, 그러면 가입할 수 없어요. 만 14세부터 가입할 수 있어요.</p>
      <button type="button" className="big-button yellow" onClick={() => dialog.current.close()}>확인했어요</button>
    </dialog>
  )
}

export default Terms
