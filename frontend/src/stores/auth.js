import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const isAuthenticated = ref(false)
  const userType = ref(null) // 'lecturer' или 'student'

  const login = (userData) => {
    user.value = userData
    isAuthenticated.value = true
    userType.value = userData.type
  }

  const logout = () => {
    user.value = null
    isAuthenticated.value = false
    userType.value = null
  }

  return {
    user,
    isAuthenticated,
    userType,
    login,
    logout
  }
})
