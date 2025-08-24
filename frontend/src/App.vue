<template>
  <div id="app">
    <Header />
    <LoginDemo /> <!-- Добавляем демо вход -->
    <main>
      <router-view />
    </main>
  </div>
</template>

<script>
import Header from '@/components/Layout/Header.vue'
import LoginDemo from '@/components/Auth/LoginDemo.vue' // Импортируем

export default {
  name: 'App',
  components: {
    Header,
    LoginDemo
  }
}
</script>
