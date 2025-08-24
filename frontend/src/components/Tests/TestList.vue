<template>
  <div class="test-list">
    <div class="list-header">
      <h3>Все тесты</h3>
    </div>
    
    <div class="tests-grid">
      <div 
        v-for="test in tests" 
        :key="test.id" 
        class="test-card"
        @click="handleTestClick(test)"
      >
        <div class="test-content">
          <h4>{{ test.title }}</h4>
          <p>{{ test.description }}</p>
          <div class="test-meta">
            <span class="questions">Вопросов: {{ test.questions }}</span>
            <span class="time">Время: {{ test.time }}</span>
            <span class="status" :class="test.status">
              {{ test.status === 'published' ? 'Опубликовано' : 'Черновик' }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'TestList',
  setup() {
    const authStore = useAuthStore()
    return { authStore }
  },
  data() {
    return {
      tests: [
        {
          id: 1,
          title: 'Тест по основам Vue.js',
          description: 'Проверка базовых знаний фреймворка Vue',
          questions: 10,
          time: '30 минут',
          status: 'published'
        },
        {
          id: 2,
          title: 'Компоненты и props',
          description: 'Тест на работу с компонентами и пропсами',
          questions: 15,
          time: '45 минут',
          status: 'published'
        },
        {
          id: 3,
          title: 'Состояние приложения',
          description: 'Тестирование знаний по управлению состоянием',
          questions: 12,
          time: '40 минут',
          status: 'draft'
        }
      ]
    }
  },
  methods: {
    handleTestClick(test) {
      if (this.authStore.userType === 'lecturer') {
        console.log('Редактирование теста:', test.id)
        // this.$router.push(`/tests/edit/${test.id}`)
      } else {
        console.log('Прохождение теста:', test.id)
        // this.$router.push(`/tests/take/${test.id}`)
      }
    }
  }
}
</script>

<style scoped>
.test-list {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.list-header {
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eee;
}

.list-header h3 {
  color: #2c3e50;
  font-size: 1.3rem;
}

.tests-grid {
  display: grid;
  gap: 1rem;
}

.test-card {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 6px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.test-card:hover {
  background: #e3f2fd;
  border-color: #2196f3;
  transform: translateY(-2px);
}

.test-content h4 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
  font-size: 1.1rem;
}

.test-content p {
  color: #7f8c8d;
  margin-bottom: 1rem;
  line-height: 1.4;
}

.test-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.5rem;
  font-size: 0.9rem;
}

.questions, .time {
  color: #95a5a6;
  background: #ecf0f1;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.status {
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  font-weight: 500;
}

.status.published {
  background-color: #e8f5e8;
  color: #27ae60;
}

.status.draft {
  background-color: #fff3cd;
  color: #856404;
}

@media (max-width: 768px) {
  .test-meta {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
