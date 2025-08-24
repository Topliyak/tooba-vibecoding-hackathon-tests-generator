<template>
  <nav class="navigation">
    <router-link 
      to="/lectures" 
      class="nav-link"
      :class="{ active: $route.path === '/lectures' }"
    >
      Лекции
    </router-link>
    <router-link 
      to="/tests" 
      class="nav-link"
      :class="{ active: $route.path === '/tests' }"
    >
      Тесты
    </router-link>
  </nav>
</template>

<script>
export default {
  name: 'Navigation'
}
</script>

<style scoped>
.navigation {
  display: flex;
  gap: 2rem;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  transition: background-color 0.3s ease;
}

.nav-link:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-link.active {
  background-color: #3498db;
  font-weight: 600;
}
</style>
