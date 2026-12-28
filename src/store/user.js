import { defineStore } from 'pinia'
import { loginApi, getInfoApi } from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    profile: JSON.parse(localStorage.getItem('profile') || 'null')
  }),

  getters: {
    role: (state) => (state.profile ? state.profile.role : ''),
    realName: (state) => (state.profile ? state.profile.realName : '')
  },

  actions: {
    async login(form) {
      const res = await loginApi(form)
      this.token = res.data.token
      localStorage.setItem('token', this.token)
      await this.fetchProfile()
    },

    async fetchProfile() {
      const res = await getInfoApi()
      this.profile = res.data
      localStorage.setItem('profile', JSON.stringify(this.profile))
    },

    logout() {
      this.token = ''
      this.profile = null
      localStorage.removeItem('token')
      localStorage.removeItem('profile')
    }
  }
})
