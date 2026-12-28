const BASE_URL = import.meta.env.VITE_API_URL ?? '/api'
const TOKEN_KEY = 'lets-go-ip-token'

export const getToken = () => localStorage.getItem(TOKEN_KEY)
export const saveToken = (token) => localStorage.setItem(TOKEN_KEY, token)
export const removeToken = () => localStorage.removeItem(TOKEN_KEY)

/** 무료 서버는 한동안 안 쓰면 꺼진다. 앱을 열자마자 불러서 미리 켜 둔다. */
export function wakeServer() {
  fetch(`${BASE_URL}/health`).catch(() => {})
}

// 오래 걸리는 요청 수. 하나라도 있으면 ServerNotice가 안내를 보여준다.
const SLOW_AFTER = 2500
let slowCount = 0
const listeners = new Set()

function changeSlowCount(amount) {
  slowCount += amount
  listeners.forEach((listener) => listener())
}

export const isServerSlow = () => slowCount > 0
export function subscribeServerSlow(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

async function fetchWithNotice(url, options) {
  let slow = false
  const timer = setTimeout(() => {
    slow = true
    changeSlowCount(1)
  }, SLOW_AFTER)
  try {
    return await fetch(url, options)
  } finally {
    clearTimeout(timer)
    if (slow) changeSlowCount(-1)
  }
}

/** 실패하면 화면에 그대로 보여줄 수 있는 메시지를 담아 던진다. */
export async function request(method, path, body) {
  const headers = {}
  if (body) headers['Content-Type'] = 'application/json'
  if (getToken()) headers['X-User-Token'] = getToken()

  let response
  try {
    response = await fetchWithNotice(BASE_URL + path, { method, headers, body: body && JSON.stringify(body) })
  } catch {
    throw new Error('서버에 연결하지 못했어요. 잠시 뒤에 다시 해주세요.')
  }
  const data = await response.json().catch(() => null)
  if (!response.ok) {
    const error = new Error(data?.message ?? '잠시 문제가 생겼어요. 조금 뒤에 다시 해주세요.')
    error.status = response.status
    throw error
  }
  return data
}
