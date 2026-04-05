import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../services/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('minechess_token'))
  const user = ref(JSON.parse(localStorage.getItem('minechess_user') || 'null'))

  const isAuthenticated = computed(() => !!token.value)

  async function loginWithGoogle(googleCredential) {
    const response = await api.post('/api/auth/google', { credential: googleCredential })
    token.value = response.data.token
    user.value = response.data.user
    localStorage.setItem('minechess_token', token.value)
    localStorage.setItem('minechess_user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('minechess_token')
    localStorage.removeItem('minechess_user')
  }

  return { user, token, isAuthenticated, loginWithGoogle, logout }
})
