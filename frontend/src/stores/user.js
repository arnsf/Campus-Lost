import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getMe, updateProfile as updateProfileApi } from '../api/auth'
import { TOKEN_KEY } from '../api/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    profile: null,
    loaded: false
  }),
  getters: {
    isLogin: (state) => !!state.token && !!state.profile,
    isAdmin: (state) => state.profile?.role === 'admin',
    displayName: (state) => state.profile?.nickname || state.profile?.username || ''
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.applyAuth(data)
      return data.user
    },
    async register(form) {
      const data = await registerApi(form)
      this.applyAuth(data)
      return data.user
    },
    applyAuth(data) {
      this.token = data.token
      this.profile = data.user
      this.loaded = true
      localStorage.setItem(TOKEN_KEY, data.token)
    },
    async updateProfile(form) {
      const user = await updateProfileApi(form)
      this.profile = user
      return user
    },
    async fetchMe() {
      if (!this.token) return null
      try {
        this.profile = await getMe()
        this.loaded = true
        return this.profile
      } catch (e) {
        this.reset()
        return null
      }
    },
    reset() {
      this.token = ''
      this.profile = null
      this.loaded = false
      localStorage.removeItem(TOKEN_KEY)
    },
    logout() {
      this.reset()
    }
  }
})
