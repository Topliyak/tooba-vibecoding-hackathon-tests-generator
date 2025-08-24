<template>
  <div class="lecture-list">
    <div class="list-header">
      <h3>Все лекции</h3>
      <p v-if="authStore.userType === 'lecturer'" class="hint">
        🔧 Нажмите на лекцию для редактирования
      </p>
      <p v-else class="hint">
        👆 Нажмите на лекцию для просмотра
      </p>
    </div>
    
    <div class="lectures-grid">
      <div 
        v-for="lecture in lectures" 
        :key="lecture.id" 
        class="lecture-card"
        @click="handleLectureClick(lecture)"
        :class="{ editable: authStore.userType === 'lecturer' }"
      >
        <div class="lecture-content">
          <h4>{{ lecture.title }}</h4>
          <p>{{ lecture.description }}</p>
          <div class="lecture-meta">
            <span class="date">{{ formatDate(lecture.date) }}</span>
            <span class="status" :class="lecture.status">
              {{ lecture.status === 'published' ? 'Опубликовано' : 'Черновик' }}
            </span>
          </div>
        </div>
        <div class="lecture-actions" v-if="authStore.userType === 'lecturer'">
          <span class="edit-badge">✏️ Редактировать</span>
        </div>
      </div>
    </div>

    <div v-if="lectures.length === 0" class="empty-state">
      <p>Пока нет лекций</p>
    </div>
  </div>
</template>

<script>
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'LectureList',
  setup() {
    const authStore = useAuthStore()
    return { authStore }
  },
  data() {
    return {
      lectures: [
        {
          id: 1,
          title: 'Введение в Vue.js',
          description: 'Основы фреймворка Vue.js и его экосистемы',
          date: '2024-01-15',
          status: 'published'
        },
        {
          id: 2,
          title: 'Компоненты Vue',
          description: 'Создание и использование компонентов',
          date: '2024-01-20',
          status: 'published'
        },
        {
          id: 3,
          title: 'Состояние приложения',
          description: 'Управление состоянием с помощью Pinia',
          date: '2024-01-25',
          status: 'draft'
        }
      ]
    }
  },
  methods: {
    handleLectureClick(lecture) {
      console.log('Кликнули на лекцию:', lecture.id)
      console.log('Тип пользователя:', this.authStore.userType)
      
      if (this.authStore.userType === 'lecturer') {
        console.log('Переход к редактированию...')
        this.$router.push({ 
          name: 'lecture-edit', 
          params: { id: lecture.id } 
        })
      } else {
        console.log('Переход к просмотру...')
        // this.$router.push({ name: 'lecture-view', params: { id: lecture.id } })
        alert(`Студент просматривает лекцию: ${lecture.title}`)
      }
    },
    formatDate(dateString) {
      return new Date(dateString).toLocaleDateString('ru-RU')
    }
  }
}
</script>

<style scoped>
.lecture-list {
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
  margin-bottom: 0.5rem;
}

.hint {
  color: #7f8c8d;
  font-size: 0.9rem;
  margin: 0;
}

.lectures-grid {
  display: grid;
  gap: 1rem;
}

.lecture-card {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 6px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.lecture-card.editable {
  border-left: 4px solid #3498db;
}

.lecture-card:hover {
  background: #e3f2fd;
  border-color: #2196f3;
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
}

.lecture-content h4 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
  font-size: 1.1rem;
}

.lecture-content p {
  color: #7f8c8d;
  margin-bottom: 1rem;
  line-height: 1.4;
}

.lecture-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.9rem;
}

.date {
  color: #95a5a6;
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

.lecture-actions {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
}

.edit-badge {
  background: #3498db;
  color: white;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  font-size: 0.8rem;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #7f8c8d;
  background: #f8f9fa;
  border-radius: 8px;
}

/* Анимация клика */
.lecture-card:active {
  transform: translateY(0);
  transition: transform 0.1s;
}
</style>
