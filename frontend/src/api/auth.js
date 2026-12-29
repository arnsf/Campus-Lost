import request from './request'

//登录：返回 { token, user }
export const login = (data) => request.post('/auth/login', data)

//注册普通用户：成功后同样返回 { token, user }
export const register = (data) => request.post('/auth/register', data)

//当前登录用户
export const getMe = () => request.get('/auth/me')

//修改个人资料：nickname / avatar 不传表示不修改
export const updateProfile = (data) => request.put('/auth/profile', data)

//修改密码：{ oldPassword, newPassword }
export const changePassword = (data) => request.put('/auth/password', data)
