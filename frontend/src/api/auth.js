import request from './request'

export const authApi = {
  captcha: () => request.get('/auth/captcha'),
  login: (data) => request.post('/auth/login', data),
  guest: () => request.post('/auth/guest'),
  register: (data) => request.post('/auth/register', data),
  me: () => request.get('/auth/me'),
  sendResetCode: (data) => request.post('/auth/password/reset-code', data),
  resetPassword: (data) => request.post('/auth/password/reset', data)
}
