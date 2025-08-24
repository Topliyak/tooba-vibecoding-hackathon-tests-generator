<template>
  <div class="home-view">
    <div class="container">
      <div class="welcome-section">
        <h2>Добро пожаловать на образовательную платформу</h2>
        <p>Выберите раздел для просмотра материалов</p>
        
        <div class="section-cards">
          <router-link to="/lectures" class="section-card">
            <div class="card-content">
              <h3>Лекции</h3>
              <p>Доступ к учебным материалам и презентациям</p>
            </div>
          </router-link>
          
          <router-link to="/tests" class="section-card">
            <div class="card-content">
              <h3>Тесты</h3>
              <p>Проверка знаний и практические задания</p>
            </div>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HomeView'
}
</script>

<style scoped>
.home-view {
  padding: 2rem 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.welcome-section {
  text-align: center;
  margin-bottom: 3rem;
}

.welcome-section h2 {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #2c3e50;
}

.welcome-section p {
  font-size: 1.1rem;
  color: #7f8c8d;
  margin-bottom: 2rem;
}

.section-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
  margin-top: 2rem;
}

.section-card {
  display: block;
  background: white;
  padding: 2rem;
  border-radius: 8px;
  text-decoration: none;
  color: inherit;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.section-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0,0,0,0.15);
}

.card-content h3 {
  font-size: 1.5rem;
  margin-bottom: 1rem;
  color: #2c3e50;
}

.card-content p {
  color: #7f8c8d;
  line-height: 1.5;
}
</style>
