<template>
  <div class="lecture-edit">
    <div class="edit-header">
      <h2>Редактирование лекции</h2>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="goBack">← Назад</button>
        <button class="btn btn-primary" @click="saveLecture">Сохранить</button>
      </div>
    </div>

    <div class="edit-content">
      <div class="section">
        <div class="form-group">
          <label>Название лекции *</label>
          <input 
            v-model="title" 
            type="text" 
            placeholder="Введите название лекции"
            class="form-input"
          >
        </div>

        <div class="form-group">
          <label>Файлы</label>
          <ul>
            <li v-for="file in files" :key="file.id" style="display:flex;align-items:center;gap:8px;">
              <span>{{ file.name }}</span>
              <button class="btn btn-danger btn-sm" @click="removeFile(file)">Удалить</button>
            </li>
          </ul>
          <input type="file" multiple @change="handleFileChange" ref="fileInput" style="display:none;">
          <button class="btn btn-outline" @click="$refs.fileInput.click()">+ Добавить файлы</button>
          <ul>
            <li v-for="file in newFiles" :key="file.name" style="color: #3498db;">{{ file.name }}</li>
          </ul>
        </div>
      </div>
    </div>

    <div v-if="message" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'LectureEdit',
  props: {
    lectureId: {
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
      title: '',
      files: [],      // [{id, name}]
      filesToRemove: [],
      newFiles: [],   // [File, ...]
      message: null
    }
  },
  mounted() {
    this.loadLecture()
  },
  methods: {
    async loadLecture() {
      // Замените на свой API-запрос
      // Пример:
      // const res = await fetch(`/api/lectures/${this.lectureId}`)
      // const data = await res.json()
      // this.title = data.title
      // this.files = data.files
      this.title = 'Пример лекции'
      this.files = [
        { id: 1, name: 'file1.pdf' },
        { id: 2, name: 'file2.docx' }
      ]
    },
    handleFileChange(e) {
      const files = Array.from(e.target.files)
      this.newFiles.push(...files)
      e.target.value = ''
    },
    removeFile(file) {
      this.filesToRemove.push(file)
      this.files = this.files.filter(f => f.id !== file.id)
    },
    async saveLecture() {
      if (!this.title.trim()) {
        this.showMessage('Введите название лекции', 'error')
        return
      }
      try {
        // 1. Сохраняем название
        // await fetch(`/api/lectures/${this.lectureId}`, { method: 'PUT', body: JSON.stringify({ title: this.title }) })
        // 2. Удаляем файлы
        for (const file of this.filesToRemove) {
          // await fetch(`/api/lectures/${this.lectureId}/files/${file.id}`, { method: 'DELETE' })
        }
        // 3. Добавляем новые файлы
        for (const file of this.newFiles) {
          const formData = new FormData()
          formData.append('file', file)
          // await fetch(`/api/lectures/${this.lectureId}/files`, { method: 'POST', body: formData })
        }
        this.showMessage('Лекция обновлена', 'success')
        this.filesToRemove = []
        this.newFiles = []
        setTimeout(() => this.goBack(), 1500)
      } catch (e) {
        this.showMessage('Ошибка сохранения', 'error')
      }
    },
    goBack() {
      this.router.push('/lectures')
    },
    showMessage(text, type = 'info') {
      this.message = { text, type }
      setTimeout(() => { this.message = null }, 3000)
    }
  }
}
</script>

<style scoped>
.lecture-edit {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.edit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #eee;
}

.header-actions {
  display: flex;
  gap: 1rem;
}

.section {
  background: white;
  padding: 2rem;
  margin-bottom: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-input, .form-textarea, .form-select {
  width: 100%;
  padding: 0.75rem;
  border: 2px solid #ddd;
  border-radius: 6px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-input:focus, .form-textarea:focus, .form-select:focus {
  outline: none;
  border-color: #3498db;
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #2c3e50;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover {
  background: #2980b9;
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover {
  background: #7f8c8d;
}

.btn-danger {
  background: #e74c3c;
  color: white;
}

.btn-danger:hover {
  background: #c0392b;
}

.btn-outline {
  background: transparent;
  border: 2px solid #3498db;
  color: #3498db;
}

.btn-outline:hover {
  background: #3498db;
  color: white;
}

.btn-sm {
  padding: 0.25rem 0.5rem;
  font-size: 0.875rem;
}

.link-item, .answer-item {
  display: flex;
  gap: 1rem;
  margin-bottom: 0.5rem;
  align-items: center;
}

.link-item input, .answer-item input {
  flex: 1;
}

.answer-inputs {
  display: flex;
  gap: 1rem;
  flex: 1;
  align-items: center;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0;
  font-weight: normal;
}

.question-card {
  background: #f8f9fa;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  border-radius: 8px;
  border-left: 4px solid #3498db;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.answers-section {
  margin-bottom: 1.5rem;
}

.empty-state {
  text-align: center;
  padding: 2rem;
  color: #7f8c8d;
  background: #f8f9fa;
  border-radius: 8px;
}

.message {
  padding: 1rem;
  border-radius: 6px;
  margin: 1rem 0;
  text-align: center;
}

.message.success {
  background: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.message.error {
  background: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

.message.info {
  background: #d1ecf1;
  color: #0c5460;
  border: 1px solid #bee5eb;
}

hr {
  border: none;
  border-top: 1px solid #ddd;
  margin: 1.5rem 0;
}

@media (max-width: 768px) {
  .edit-header {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .link-item, .answer-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .answer-inputs {
    flex-direction: column;
  }
}
</style>
