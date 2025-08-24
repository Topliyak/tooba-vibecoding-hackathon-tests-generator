<template>
  <div class="test-edit">
    <div class="edit-header">
      <h2>{{ isCreating ? 'Создание нового теста' : 'Редактирование теста' }}</h2>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="goBack">← Назад</button>
        <button class="btn btn-primary" @click="saveTest" :disabled="saving">
          {{ saving ? 'Сохранение...' : 'Сохранить тест' }}
        </button>
      </div>
    </div>

    <!-- Показываем загрузку -->
    <div v-if="loading" class="loading-state">
      <p>Загружаем данные теста...</p>
    </div>

    <div v-else class="edit-content">
      <!-- Основная информация о тесте -->
      <div class="section">
        <h3>Основная информация</h3>

        <div class="form-row">
          <div class="form-group">
            <label>Название теста *</label>
            <input
                v-model="testData.title"
                type="text"
                placeholder="Введите название теста"
                class="form-input"
            >
          </div>
          <div class="form-group">
            <label>Статус</label>
            <select v-model="testData.status" class="form-select">
              <option value="draft">Черновик</option>
              <option value="published">Опубликовано</option>
              <option value="active">Активно</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label>Описание теста</label>
          <textarea
              v-model="testData.description"
              placeholder="Краткое описание теста"
              class="form-textarea"
          ></textarea>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Ограничение по времени (минуты)</label>
            <input
                v-model.number="testData.time_limit"
                type="number"
                min="1"
                placeholder="0 - без ограничений"
                class="form-input"
            >
          </div>
          <div class="form-group">
            <label>Максимальная оценка</label>
            <input
                v-model.number="testData.max_score"
                type="number"
                min="1"
                placeholder="100"
                class="form-input"
            >
          </div>
        </div>
      </div>

      <!-- Вопросы теста -->
      <div class="section">
        <div class="section-header">
          <h3>Вопросы теста ({{ questions.length }})</h3>
          <button class="btn btn-outline" @click="addQuestion">+ Добавить вопрос</button>
        </div>

        <div v-if="questions.length === 0" class="empty-state">
          <p>В тесте пока нет вопросов</p>
          <button class="btn btn-primary" @click="addQuestion">Добавить первый вопрос</button>
        </div>

        <div v-for="(question, questionIndex) in questions" :key="question.tempId" class="question-card">
          <div class="question-header">
            <h4>Вопрос {{ questionIndex + 1 }}</h4>
            <button class="btn btn-danger btn-sm" @click="removeQuestion(questionIndex)">
              Удалить вопрос
            </button>
          </div>

          <div class="form-group">
            <label>Текст вопроса *</label>
            <textarea
                v-model="question.text"
                placeholder="Введите текст вопроса"
                class="form-textarea"
            ></textarea>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>Тип вопроса</label>
              <select v-model="question.type" class="form-select" @change="onQuestionTypeChange(question)">
                <option value="single">Один правильный ответ</option>
                <option value="multiple">Несколько правильных ответов</option>
                <option value="text">Текстовый ответ</option>
              </select>
            </div>
            <div class="form-group">
              <label>Баллы за вопрос</label>
              <input
                  v-model.number="question.points"
                  type="number"
                  min="1"
                  placeholder="1"
                  class="form-input"
              >
            </div>
          </div>

          <!-- Варианты ответов (только для single/multiple) -->
          <div v-if="question.type !== 'text'" class="answers-section">
            <label>Варианты ответов</label>

            <div v-for="(answer, answerIndex) in question.answers" :key="answer.tempId" class="answer-item">
              <div class="answer-inputs">
                <input
                    v-model="answer.text"
                    type="text"
                    placeholder="Текст варианта ответа"
                    class="form-input"
                >
                <label class="checkbox-label">
                  <input
                      v-if="question.type === 'single'"
                      type="radio"
                      :name="'question_' + question.tempId"
                      :value="answerIndex"
                      :checked="answer.is_correct"
                      @change="setCorrectAnswer(question, answerIndex)"
                  >
                  <input
                      v-else
                      type="checkbox"
                      v-model="answer.is_correct"
                  >
                  Правильный
                </label>
              </div>
              <button class="btn btn-danger btn-sm" @click="removeAnswer(question, answerIndex)">
                Удалить
              </button>
            </div>

            <button class="btn btn-outline btn-sm" @click="addAnswer(question)">
              + Добавить вариант
            </button>
          </div>

          <!-- Правильный ответ для текстовых вопросов -->
          <div v-else class="form-group">
            <label>Правильный ответ</label>
            <input
                v-model="question.correct_answer"
                type="text"
                placeholder="Введите правильный ответ"
                class="form-input"
            >
          </div>
        </div>
      </div>
    </div>

    <!-- Сообщения -->
    <div v-if="message" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import apiService from '@/services/api'

export default {
  name: 'TestEdit',
  props: {
    id: {
      type: [String, Number],
      default: null
    }
  },
  setup() {
    const router = useRouter()
    return { router }
  },
  data() {
    return {
      testData: {
        title: '',
        description: '',
        status: 'draft',
        time_limit: null,
        max_score: 100
      },
      questions: [],
      loading: false,
      saving: false,
      message: null,
      nextTempId: 1
    }
  },
  computed: {
    isCreating() {
      return !this.id
    }
  },
  async mounted() {
    if (!this.isCreating) {
      await this.loadTest()
    }
  },
  methods: {
    async loadTest() {
      this.loading = true
      try {
        const response = await apiService.getTest(this.id)
        const test = response.data || response

        this.testData = {
          title: test.title || '',
          description: test.description || '',
          status: test.status || 'draft',
          time_limit: test.time_limit || null,
          max_score: test.max_score || 100
        }

        // Преобразуем вопросы из API в формат компонента
        this.questions = (test.questions || []).map(question => ({
          id: question.id,
          tempId: this.nextTempId++,
          text: question.text || '',
          type: question.type || 'single',
          points: question.points || 1,
          correct_answer: question.correct_answer || '',
          answers: (question.answers || []).map(answer => ({
            id: answer.id,
            tempId: this.nextTempId++,
            text: answer.text || '',
            is_correct: answer.is_correct || false
          }))
        }))

        console.log('Загружен тест:', test)
      } catch (error) {
        this.showMessage('Ошибка загрузки теста: ' + error.message, 'error')
        console.error('Ошибка загрузки теста:', error)
      } finally {
        this.loading = false
      }
    },

    addQuestion() {
      const newQuestion = {
        tempId: this.nextTempId++,
        text: '',
        type: 'single',
        points: 1,
        correct_answer: '',
        answers: [
          { tempId: this.nextTempId++, text: '', is_correct: false },
          { tempId: this.nextTempId++, text: '', is_correct: false }
        ]
      }
      this.questions.push(newQuestion)
    },

    removeQuestion(index) {
      if (confirm('Удалить этот вопрос?')) {
        this.questions.splice(index, 1)
      }
    },

    addAnswer(question) {
      question.answers.push({
        tempId: this.nextTempId++,
        text: '',
        is_correct: false
      })
    },

    removeAnswer(question, index) {
      if (question.answers.length > 1) {
        question.answers.splice(index, 1)
      } else {
        alert('В вопросе должен быть хотя бы один вариант ответа')
      }
    },

    setCorrectAnswer(question, correctIndex) {
      // Для single choice - только один правильный ответ
      question.answers.forEach((answer, index) => {
        answer.is_correct = index === correctIndex
      })
    },

    onQuestionTypeChange(question) {
      if (question.type === 'text') {
        // Для текстовых вопросов убираем варианты ответов
        question.answers = []
      } else if (question.answers.length === 0) {
        // Если переключились на choice вопросы - добавляем варианты
        question.answers = [
          { tempId: this.nextTempId++, text: '', is_correct: false },
          { tempId: this.nextTempId++, text: '', is_correct: false }
        ]
      }

      if (question.type === 'single') {
        // Для single choice оставляем только один правильный ответ
        let hasCorrect = false
        question.answers.forEach(answer => {
          if (answer.is_correct && hasCorrect) {
            answer.is_correct = false
          }
          if (answer.is_correct) {
            hasCorrect = true
          }
        })
      }
    },

    validateTest() {
      if (!this.testData.title.trim()) {
        this.showMessage('Введите название теста', 'error')
        return false
      }

      if (this.questions.length === 0) {
        this.showMessage('Добавьте хотя бы один вопрос', 'error')
        return false
      }

      for (let i = 0; i < this.questions.length; i++) {
        const question = this.questions[i]

        if (!question.text.trim()) {
          this.showMessage(`Введите текст для вопроса ${i + 1}`, 'error')
          return false
        }

        if (question.type !== 'text') {
          if (question.answers.length < 2) {
            this.showMessage(`В вопросе ${i + 1} должно быть минимум 2 варианта ответа`, 'error')
            return false
          }

          const hasCorrectAnswer = question.answers.some(answer => answer.is_correct)
          if (!hasCorrectAnswer) {
            this.showMessage(`В вопросе ${i + 1} нет правильного ответа`, 'error')
            return false
          }

          const emptyAnswers = question.answers.filter(answer => !answer.text.trim())
          if (emptyAnswers.length > 0) {
            this.showMessage(`В вопросе ${i + 1} есть пустые варианты ответов`, 'error')
            return false
          }
        } else if (!question.correct_answer.trim()) {
          this.showMessage(`Введите правильный ответ для вопроса ${i + 1}`, 'error')
          return false
        }
      }

      return true
    },

    async saveTest() {
      if (!this.validateTest()) {
        return
      }

      this.saving = true
      try {
        const testPayload = {
          ...this.testData,
          questions: this.questions.map(question => ({
            id: question.id,
            text: question.text,
            type: question.type,
            points: question.points,
            correct_answer: question.correct_answer,
            answers: question.answers.map(answer => ({
              id: answer.id,
              text: answer.text,
              is_correct: answer.is_correct
            }))
          }))
        }

        let response
        if (this.isCreating) {
          response = await apiService.createTest(testPayload)
          this.showMessage('Тест создан успешно!', 'success')
        } else {
          response = await apiService.updateTest(this.id, testPayload)
          this.showMessage('Тест обновлен успешно!', 'success')
        }

        // Если создавали новый тест, переходим к его редактированию
        if (this.isCreating && response) {
          const newTestId = response.data?.id || response.id
          if (newTestId) {
            setTimeout(() => {
              this.router.push({ name: 'test-edit', params: { id: newTestId } })
            }, 1500)
          }
        }

        console.log('Тест сохранен:', response)

      } catch (error) {
        this.showMessage('Ошибка сохранения теста: ' + error.message, 'error')
        console.error('Ошибка сохранения теста:', error)
      } finally {
        this.saving = false
      }
    },

    goBack() {
      this.router.push('/tests')
    },

    showMessage(text, type = 'info') {
      this.message = { text, type }
      setTimeout(() => { this.message = null }, 5000)
    }
  }
}
</script>

<style scoped>
.test-edit {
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

.loading-state {
  text-align: center;
  padding: 3rem;
  color: #7f8c8d;
}

.section {
  background: white;
  padding: 2rem;
  margin-bottom: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.section h3 {
  color: #2c3e50;
  margin-bottom: 1.5rem;
  font-size: 1.3rem;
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
  border-color: #e67e22;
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

.question-card {
  background: #f8f9fa;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  border-radius: 8px;
  border-left: 4px solid #e67e22;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.question-header h4 {
  color: #2c3e50;
  margin: 0;
}

.answers-section {
  margin-bottom: 1.5rem;
}

.answer-item {
  display: flex;
  gap: 1rem;
  margin-bottom: 0.5rem;
  align-items: center;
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
  white-space: nowrap;
}

.empty-state {
  text-align: center;
  padding: 2rem;
  color: #7f8c8d;
  background: #f8f9fa;
  border-radius: 8px;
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
  background: #e67e22;
  color: white;
}

.btn-primary:hover {
  background: #d35400;
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-danger {
  background: #e74c3c;
  color: white;
}

.btn-outline {
  background: transparent;
  border: 2px solid #e67e22;
  color: #e67e22;
}

.btn-outline:hover {
  background: #e67e22;
  color: white;
}

.btn-sm {
  padding: 0.25rem 0.5rem;
  font-size: 0.875rem;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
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

@media (max-width: 768px) {
  .edit-header {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .answer-item {
    flex-direction: column;
    align-items: stretch;
  }

  .answer-inputs {
    flex-direction: column;
  }
}
</style>