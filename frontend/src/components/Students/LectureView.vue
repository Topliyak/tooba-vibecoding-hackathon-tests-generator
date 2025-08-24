<template>
  <div class="lecture-view">
    <!-- Показываем загрузку -->
    <div v-if="loading" class="loading-state">
      <p>Загружаем лекцию...</p>
    </div>

    <!-- Показываем ошибку если есть -->
    <div v-if="error" class="error-state">
      <p>Ошибка загрузки: {{ error }}</p>
      <button class="btn btn-primary" @click="loadLecture">Попробовать снова</button>
    </div>

    <div v-else-if="!loading" class="lecture-content">
      <!-- Заголовок лекции -->
      <div class="lecture-header">
        <button class="btn btn-secondary back-btn" @click="goBack">← Назад к лекциям</button>
        <div class="lecture-title-section">
          <h1>{{ lecture.title || 'Лекция без названия' }}</h1>
          <p v-if="lecture.description" class="lecture-description">{{ lecture.description }}</p>
          <div class="lecture-meta">
            <span class="date">📅 {{ formatDate(lecture.created_at) }}</span>
            <span v-if="lecture.files && lecture.files.length > 0" class="files-count">
              📎 Материалов: {{ lecture.files.length }}
            </span>
          </div>
        </div>
      </div>

      <!-- Конспект лекции -->
      <div v-if="lecture.summary" class="summary-section">
        <h2>📝 Конспект лекции</h2>
        <div class="summary-content" v-html="formattedSummary"></div>
      </div>

      <!-- Материалы лекции -->
      <div v-if="lecture.files && lecture.files.length > 0" class="files-section">
        <h2>📚 Материалы лекции</h2>
        <div class="files-grid">
          <div v-for="file in lecture.files" :key="file.id" class="file-card" @click="openFile(file)">
            <div class="file-icon">{{ getFileIcon(file.name || file.filename) }}</div>
            <div class="file-info">
              <h4>{{ file.name || file.filename }}</h4>
              <p v-if="file.size" class="file-size">{{ formatFileSize(file.size) }}</p>
              <p class="file-type">{{ getFileType(file.name || file.filename) }}</p>
            </div>
            <div class="file-action">
              <span>Открыть →</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Пустое состояние если нет материалов -->
      <div v-if="!lecture.summary && (!lecture.files || lecture.files.length === 0)" class="empty-materials">
        <div class="empty-card">
          <h3>📋 Материалы пока не добавлены</h3>
          <p>Лектор еще не загрузил материалы к этой лекции</p>
        </div>
      </div>

      <!-- Связанные тесты -->
      <div class="related-tests">
        <h2>📝 Тесты по лекции</h2>
        <p class="tests-hint">Проверьте свои знания по материалу лекции</p>
        <button class="btn btn-primary" @click="goToTests">
          Перейти к тестам →
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import apiService from '@/services/api'

export default {
  name: 'LectureView',
  props: {
    id: {
      type: [String, Number],
      required: true
    }
  },
  setup() {
    const router = useRouter()
    return { router }
  },
  data() {
    return {
      lecture: {},
      loading: false,
      error: null
    }
  },
  computed: {
    formattedSummary() {
      if (!this.lecture.summary) return ''

      // Форматируем конспект для красивого отображения
      return this.lecture.summary
          .replace(/\n\n/g, '</p><p>')
          .replace(/\n/g, '<br>')
          .replace(/^/, '<p>')
          .replace(/$/, '</p>')
          .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
          .replace(/\*(.*?)\*/g, '<em>$1</em>')
          .replace(/### (.*?)(<br>|<\/p>)/g, '<h3>$1</h3>')
          .replace(/## (.*?)(<br>|<\/p>)/g, '<h2>$1</h2>')
    }
  },
  async mounted() {
    await this.loadLecture()
  },
  methods: {
    async loadLecture() {
      this.loading = true
      this.error = null

      try {
        // Пока используем лекторский эндпоинт, в будущем может быть отдельный для студентов
        const response = await apiService.getLecture(this.id)
        this.lecture = response.data || response
        console.log('Загружена лекция для просмотра:', this.lecture)
      } catch (error) {
        this.error = error.message
        console.error('Ошибка загрузки лекции:', error)
      } finally {
        this.loading = false
      }
    },

    openFile(file) {
      // В реальном приложении здесь будет ссылка на файл
      const fileUrl = file.url || `${apiService.baseURL}/files/${file.id}`
      window.open(fileUrl, '_blank')
    },

    getFileIcon(filename) {
      const ext = filename.toLowerCase().split('.').pop()
      const icons = {
        'pdf': '📄',
        'doc': '📝', 'docx': '📝',
        'ppt': '📊', 'pptx': '📊',
        'txt': '📄',
        'mp3': '🎵', 'wav': '🎵',
        'mp4': '🎥',
        'default': '📎'
      }
      return icons[ext] || icons.default
    },

    getFileType(filename) {
      const ext = filename.toLowerCase().split('.').pop()
      const types = {
        'pdf': 'PDF документ',
        'doc': 'Word документ', 'docx': 'Word документ',
        'ppt': 'PowerPoint презентация', 'pptx': 'PowerPoint презентация',
        'txt': 'Текстовый файл',
        'mp3': 'Аудиозапись', 'wav': 'Аудиозапись',
        'mp4': 'Видеозапись'
      }
      return types[ext] || 'Файл'
    },

    formatFileSize(bytes) {
      if (!bytes) return ''
      const sizes = ['Б', 'КБ', 'МБ', 'ГБ']
      const i = Math.floor(Math.log(bytes) / Math.log(1024))
      return Math.round(bytes / Math.pow(1024, i) * 100) / 100 + ' ' + sizes[i]
    },

    formatDate(dateString) {
      if (!dateString) return 'Дата не указана'
      return new Date(dateString).toLocaleDateString('ru-RU', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      })
    },

    goBack() {
      this.router.push('/lectures')
    },

    goToTests() {
      this.router.push('/tests')
    }
  }
}
</script>

<style scoped>
.lecture-view {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.loading-state, .error-state {
  text-align: center;
  padding: 3rem;
  color: #7f8c8d;
}

.error-state {
  background: #fff5f5;
  border: 1px solid #fed7d7;
  border-radius: 8px;
  color: #c53030;
}

.lecture-header {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.back-btn {
  margin-bottom: 1.5rem;
}

.lecture-title-section h1 {
  color: #2c3e50;
  font-size: 2.5rem;
  margin-bottom: 1rem;
  line-height: 1.2;
}

.lecture-description {
  color: #7f8c8d;
  font-size: 1.2rem;
  margin-bottom: 1.5rem;
  line-height: 1.5;
}

.lecture-meta {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
  font-size: 1rem;
  color: #95a5a6;
}

.summary-section {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.summary-section h2 {
  color: #2c3e50;
  margin-bottom: 1.5rem;
  font-size: 1.8rem;
}

.summary-content {
  line-height: 1.8;
  color: #34495e;
  font-size: 1.1rem;
}

.summary-content p {
  margin-bottom: 1rem;
}

.summary-content h2, .summary-content h3 {
  margin: 1.5rem 0 1rem 0;
  color: #2c3e50;
}

.files-section {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.files-section h2 {
  color: #2c3e50;
  margin-bottom: 1.5rem;
  font-size: 1.8rem;
}

.files-grid {
  display: grid;
  gap: 1rem;
}

.file-card {
  display: flex;
  align-items: center;
  padding: 1.5rem;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid #3498db;
}

.file-card:hover {
  background: #e3f2fd;
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(52, 152, 219, 0.2);
}

.file-icon {
  font-size: 2.5rem;
  margin-right: 1.5rem;
}

.file-info {
  flex: 1;
}

.file-info h4 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
  font-size: 1.2rem;
}

.file-size, .file-type {
  color: #7f8c8d;
  font-size: 0.9rem;
  margin: 0;
}

.file-action {
  color: #3498db;
  font-weight: 600;
}

.empty-materials {
  margin-bottom: 2rem;
}

.empty-card {
  background: white;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  text-align: center;
  color: #7f8c8d;
}

.related-tests {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 2rem;
  border-radius: 12px;
  text-align: center;
}

.related-tests h2 {
  margin-bottom: 1rem;
  font-size: 1.8rem;
}

.tests-hint {
  margin-bottom: 2rem;
  font-size: 1.1rem;
  opacity: 0.9;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s;
  text-decoration: none;
  display: inline-block;
}

.btn-primary {
  background: white;
  color: #667eea;
  font-weight: 600;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0,0,0,0.2);
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover {
  background: #7f8c8d;
}

@media (max-width: 768px) {
  .lecture-view {
    padding: 10px;
  }

  .lecture-title-section h1 {
    font-size: 2rem;
  }

  .lecture-meta {
    flex-direction: column;
    gap: 0.5rem;
  }

  .file-card {
    flex-direction: column;
    text-align: center;
    gap: 1rem;
  }

  .file-icon {
    margin-right: 0;
  }
}
</style>