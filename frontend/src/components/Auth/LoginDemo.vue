<template>
  <div class="login-demo">
    <h3>Демо вход (для теста)</h3>
    <div class="login-buttons">
      <button @click="loginAsLecturer" class="btn btn-primary">Войти как Лектор</button>
      <button @click="loginAsStudent" class="btn btn-secondary">Войти как Студент</button>
      <button @click="logout" class="btn btn-danger">Выйти</button>
    </div>
    <div class="user-info" v-if="authStore.isAuthenticated">
      <p>Текущий пользователь: <strong>{{ authStore.userType }}</strong></p>
    </div>
  </div>
</template>

<script>
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'LoginDemo',
  setup() {
    const authStore = useAuthStore()
    return { authStore }
  },
  methods: {
    loginAsLecturer() {
      this.authStore.login({
        id: 1,
        name: 'Преподаватель',
        email: 'lecturer@example.com',
        type: 'lecturer'
      })
      alert('Вошел как лектор! Теперь можно редактировать лекции.')
    },
    loginAsStudent() {
      this.authStore.login({
        id: 2,
        name: 'Студент',
        email: 'student@example.com',
        type: 'student'
      })
      alert('Вошел как студент! Режим просмотра.')
    },
    logout() {
      this.authStore.logout()
      alert('Вышел из системы!')
    }
  }
}
</script>

<style scoped>
.login-demo {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 8px;
  margin: 1rem 0;
  text-align: center;
}

.login-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin: 1rem 0;
  flex-wrap: wrap;
}

.user-info {
  margin-top: 1rem;
  padding: 0.5rem;
  background: #e3f2fd;
  border-radius: 4px;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-danger {
  background: #e74c3c;
  color: white;
}
</style>
