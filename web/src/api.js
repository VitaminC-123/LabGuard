let token = sessionStorage.getItem('token')

export const session = () => token ? JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))) : null

export function logout() {
  token = null
  sessionStorage.removeItem('token')
}

export async function api(path, method = 'GET', body) {
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`
  const res = await fetch('/api' + path, { method, headers, body: body && JSON.stringify(body) })
  if (res.status === 401) {
    logout()
    if (path !== '/auth/login') location.reload()
  }
  if (!res.ok) {
    const messages = {
      400: '输入内容不正确',
      401: path === '/auth/login' ? '用户名或密码错误' : '登录已过期',
      403: '没有操作权限',
      404: '数据不存在',
      409: '数据重复或仍被使用',
      500: '服务器错误，请确认后端已启动'
    }
    throw new Error(messages[res.status] ?? `请求失败（${res.status}）`)
  }
  const text = await res.text()
  return text ? JSON.parse(text) : null
}

export async function login(username, password) {
  token = (await api('/auth/login', 'POST', { username, password })).token
  sessionStorage.setItem('token', token)
}
