import { useSyncExternalStore } from 'react'
import { isServerSlow, subscribeServerSlow } from '../../api.js'
import './ServerNotice.css'

/** 서버가 켜지느라 오래 걸릴 때 고장 난 것이 아니라고 알려준다. */
function ServerNotice() {
  const slow = useSyncExternalStore(subscribeServerSlow, isServerSlow)

  return (
    <div className="server-notice" role="status">
      {slow && (
        <div className="server-notice-box">
          <span className="server-notice-spinner" aria-hidden="true" />
          <p>
            <strong>서버를 켜고 있어요</strong>
            1분쯤 걸릴 수 있어요. 조금만 기다려 주세요.
          </p>
        </div>
      )}
    </div>
  )
}

export default ServerNotice
