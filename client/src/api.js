const BASE_URL = import.meta.env.VITE_API_URL ?? '/api'
const TOKEN_KEY = 'lets-go-ip-token'

export const getToken = () => localStorage.getItem(TOKEN_KEY)
export const saveToken = (token) => localStorage.setItem(TOKEN_KEY, token)
export const removeToken = () => localStorage.removeItem(TOKEN_KEY)

/** 실패하면 화면에 그대로 보여줄 수 있는 메시지를 담아 던진다. */
export async function request(method, path, body) {
  const headers = {}
  if (body) headers['Content-Type'] = 'application/json'
  if (getToken()) headers['X-User-Token'] = getToken()

  let response
  try {
    response = await fetch(BASE_URL + path, { method, headers, body: body && JSON.stringify(body) })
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
