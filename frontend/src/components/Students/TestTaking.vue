<template>
  <div class="test-taking">
    <!-- Показываем загрузку -->
    <div v-if="loading" class="loading-state">
      <p>Загружаем тест...</p>
    </div>

    <!-- Показываем ошибку если есть -->
    <div v-if="error" class="error-state">
      <p>Ошибка загрузки: {{ error }}</p>
      <button class="btn btn-primary" @click="loadTest">Попробовать снова</button>
    </div>

    <!-- Прохождение теста -->
    <div v-else-if="!loading && !testCompleted" class="test-content">
      <!-- Заголовок теста -->
      <div class="test-header">
        <div class="test-info">
          <h1>{{ test.title }}</h1>
          <p v-if="test.description">{{ test.description }}</p>
          <div class="test-meta">
            <span>📝 Вопросов: {{ questions.length }}</span>
            <span v-if="test.time_limit">⏱️ Время: {{ formatTime(test.time_limit) }}</span>
            <span v-if="test.max_score">🎯 Максимум баллов: {{ test.max_score }}</span>
          </div>
        </div>

        <!-- Таймер -->
        <div v-if="test.time_limit && testStarted" class="timer">
          <div class="timer-display" :class="{ warning: timeRemaining <= 300 }">
            ⏰ {{ formatTimeRemaining(timeRemaining) }}
          </div>
          <div class="timer-progress">
            <div class="progress-bar" :style="{ width: timeProgressPercent + '%' }"></div>
          </div>
        </div>
      </div>

      <!-- Кнопка начала теста -->
      <div v-if="!testStarted" class="test-start">
        <div class="start-card">
          <h2>Готовы начать тест?</h2>
          <p>После нажатия кнопки "Начать" вы не сможете остановить тест</p>
          <ul class="test-rules">
            <li>Вопросов в тесте: {{ questions.length }}</li>
            <li v-if="test.time_limit">Время на прохождение: {{ formatTime(test.time_limit) }}</li>
            <li v-else>Время не ограничено</li>
            <li>Можно менять ответы до завершения теста</li>
          </ul>
          <button class="btn btn-primary btn-large" @click="startTest">
            🚀 Начать тест
          </button>
        </div>
      </div>

      <!-- Вопросы теста -->
      <div v-else class="questions-section">
        <div class="progress-indicator">
          <span>Прогресс: {{ answeredQuestions }}/{{ questions.length }}</span>
          <div class="question-progress">
            <div class="progress-fill" :style="{ width: (answeredQuestions / questions.length) * 100 + '%' }"></div>
          </div>
        </div>

        <div v-for="(question, index) in questions" :key="question.id || index" class="question-card">
          <div class="question-header">
            <h3>Вопрос {{ index + 1 }} из {{ questions.length }}</h3>
            <span class="question-points">{{ question.points || 1 }} {{ pluralize(question.points || 1, 'балл', 'балла', 'баллов') }}</span>
          </div>

          <div class="question-text">{{ question.text }}</div>

          <!-- Варианты ответов для single/multiple choice -->
          <div v-if="question.type !== 'text'" class="answers-section">
            <div
                v-for="(answer, answerIndex) in question.answers"
                :key="answer.id || answerIndex"
                class="answer-option"
                @click="selectAnswer(index, answerIndex, question.type === 'single')"
            >
              <input
                  v-if="question.type === 'single'"
                  type="radio"
                  :name="'question_' + index"
                  :value="answerIndex"
                  :checked="isAnswerSelected(index, answerIndex)"
                  @change="selectAnswer(index, answerIndex, true)"
              >
              <input
                  v-else
                  type="checkbox"
                  :checked="isAnswerSelected(index, answerIndex)"
                  @change="selectAnswer(index, answerIndex, false)"
              >
              <label>{{ answer.text }}</label>
            </div>
          </div>

          <!-- Текстовый ответ -->
          <div v-else class="text-answer-section">
            <textarea
                v-model="userAnswers[index]"
                placeholder="Введите ваш ответ..."
                class="text-answer-input"
            ></textarea>
          </div>
        </div>

        <!-- Кнопка завершения -->
        <div class="test-completion">
          <div class="completion-info">
            <p>Проверьте свои ответы перед завершением теста</p>
            <p>Отвечено на {{ answeredQuestions }} из {{ questions.length }} вопросов</p>
          </div>
          <button
              class="btn btn-success btn-large"
              @click="completeTest"
              :disabled="answeredQuestions === 0"
          >
            ✅ Завершить тест
          </button>
        </div>
      </div>
    </div>

    <!-- Результат теста -->
    <div v-else-if="testCompleted" class="test-result">
      <div class="result-card">
        <h1>🎉 Тест завершен!</h1>
        <div class="score-display">
          <div class="score-circle">
            <span class="score-number">{{ testResult.score || '—' }}</span>
            <span class="score-total">из {{ test.max_score || '—' }}</span>
          </div>
        </div>
        <div class="result-details">
          <p><strong>Правильных ответов:</strong> {{ testResult.correctAnswers || '—' }} из {{ questions.length }}</p>
          <p><strong>Время прохождения:</strong> {{ formatTime(testResult.timeSpent || 0) }}</p>
          <p><strong>Дата прохождения:</strong> {{ new Date().toLocaleDateString('ru-RU') }}</p>
        </div>
        <div class="result-actions">
          <button class="btn btn-primary" @click="goBack">← Назад к тестам</button>
          <button class="btn btn-secondary" @click="retakeTest">🔄 Пройти еще раз</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import apiService from '@/services/api'

export default {
  name: 'TestTaking',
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
      test: {},
      questions: [],
      userAnswers: {},
      loading: false,
      error: null,
      testStarted: false,
      testCompleted: false,
      testResult: {},
      startTime: null,
      timeRemaining: null,
      timer: null
    }
  },
  computed: {
    answeredQuestions() {
      return Object.keys(this.userAnswers).filter(key => {
        const answer = this.userAnswers[key]
        if (Array.isArray(answer)) {
          return answer.some(a => a)
        }
        return answer !== null && answer !== undefined && answer !== ''
      }).length
    },

    timeProgressPercent() {
      if (!this.test.time_limit) return 100
      const elapsed = this.test.time_limit * 60 - this.timeRemaining
      return (elapsed / (this.test.time_limit * 60)) * 100
    }
  },
  async mounted() {
    await this.loadTest()
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    async loadTest() {
      this.loading = true
      this.error = null

      try {
        const response = await apiService.getTest(this.id)
        this.test = response.data || response
        this.questions = this.test.questions || []

        // Инициализируем ответы пользователя
        this.userAnswers = {}
        this.questions.forEach((question, index) => {
          if (question.type === 'text') {
            this.userAnswers[index] = ''
          } else if (question.type === 'single') {
            this.userAnswers[index] = null
          } else if (question.type === 'multiple') {
            this.userAnswers[index] = new Array(question.answers.length).fill(false)
          }
        })

        console.log('Загружен тест для прохождения:', this.test)
      } catch (error) {
        this.error = error.message
        console.error('Ошибка загрузки теста:', error)
      } finally {
        this.loading = false
      }
    },

    startTest() {
      this.testStarted = true
      this.startTime = new Date()

      // Запускаем таймер если есть ограничение по времени
      if (this.test.time_limit) {
        this.timeRemaining = this.test.time_limit * 60 // переводим в секунды
        this.timer = setInterval(() => {
          this.timeRemaining--
          if (this.timeRemaining <= 0) {
            this.completeTest(true) // автозавершение
          }
        }, 1000)
      }
    },

    selectAnswer(questionIndex, answerIndex, isSingle) {
      if (isSingle) {
        this.userAnswers[questionIndex] = answerIndex
      } else {
        // Для multiple choice
        if (!this.userAnswers[questionIndex]) {
          this.userAnswers[questionIndex] = new Array(this.questions[questionIndex].answers.length).fill(false)
        }
        this.userAnswers[questionIndex][answerIndex] = !this.userAnswers[questionIndex][answerIndex]
      }
    },

    isAnswerSelected(questionIndex, answerIndex) {
      const answer = this.userAnswers[questionIndex]
      if (Array.isArray(answer)) {
        return answer[answerIndex]
      }
      return answer === answerIndex
    },

    async completeTest(autoComplete = false) {
      if (!autoComplete && this.answeredQuestions < this.questions.length) {
        if (!confirm(`Вы ответили только на ${this.answeredQuestions} из ${this.questions.length} вопросов. Завершить тест?`)) {
          return
        }
      }

      if (this.timer) {
        clearInterval(this.timer)
      }

      const timeSpent = this.startTime ? Math.floor((new Date() - this.startTime) / 1000 / 60) : 0

      try {
        // В реальном приложении здесь будет отправка ответов на сервер
        const payload = {
          testId: this.id,
          answers: this.userAnswers,
          timeSpent: timeSpent
        }

        console.log('Отправляем результаты теста:', payload)

        // Имитируем подсчет результатов (в реальности это делает сервер)
        let correctAnswers = 0
        let totalScore = 0

        this.questions.forEach((question, index) => {
          const userAnswer = this.userAnswers[index]

          if (question.type === 'single') {
            const correctAnswerIndex = question.answers.findIndex(a => a.is_correct)
            if (userAnswer === correctAnswerIndex) {
              correctAnswers++
              totalScore += question.points || 1
            }
          } else if (question.type === 'multiple') {
            const correctAnswers_q = question.answers.map(a => a.is_correct)
            const userAnswerArray = userAnswer || []

            let isCorrect = true
            for (let i = 0; i < correctAnswers_q.length; i++) {
              if (correctAnswers_q[i] !== (userAnswerArray[i] || false)) {
                isCorrect = false
                break
              }
            }

            if (isCorrect) {
              correctAnswers++
              totalScore += question.points || 1
            }
          } else if (question.type === 'text') {
            // Для текстовых вопросов сравниваем с правильным ответом
            if (userAnswer && userAnswer.toLowerCase().trim() === (question.correct_answer || '').toLowerCase().trim()) {
              correctAnswers++
              totalScore += question.points || 1
            }
          }
        })

        this.testResult = {
          score: totalScore,
          correctAnswers: correctAnswers,
          timeSpent: timeSpent
        }

        this.testCompleted = true

      } catch (error) {
        console.error('Ошибка отправки результатов теста:', error)
        alert('Ошибка при завершении теста: ' + error.message)
      }
    },

    retakeTest() {
      // Сброс состояния для повторного прохождения
      this.testStarted = false
      this.testCompleted = false
      this.testResult = {}
      this.timeRemaining = null
      this.startTime = null

      // Очищаем ответы
      this.questions.forEach((question, index) => {
        if (question.type === 'text') {
          this.userAnswers[index] = ''
        } else if (question.type === 'single') {
          this.userAnswers[index] = null
        } else if (question.type === 'multiple') {
          this.userAnswers[index] = new Array(question.answers.length).fill(false)
        }
      })
    },

    formatTime(minutes) {
      if (!minutes) return 'Не ограничено'
      return minutes >= 60 ? `${Math.floor(minutes / 60)} ч ${minutes % 60} мин` : `${minutes} мин`
    },

    formatTimeRemaining(seconds) {
      const mins = Math.floor(seconds / 60)
      const secs = seconds % 60
      return `${mins}:${secs.toString().padStart(2, '0')}`
    },

    pluralize(count, one, few, many) {
      if (count % 10 === 1 && count % 100 !== 11) return one
      if (count % 10 >= 2 && count % 10 <= 4 && (count % 100 < 10 || count % 100 >= 20)) return few
      return many
    },

    goBack() {
      this.router.push('/tests')
    }
  }
}
</script>

<style scoped>
.test-taking {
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

.test-header {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.test-info h1 {
  color: #2c3e50;
  font-size: 2rem;
  margin-bottom: 1rem;
}

.test-info p {
  color: #7f8c8d;
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
}

.test-meta {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
  color: #95a5a6;
}

.timer {
  margin-top: 1.5rem;
  text-align: center;
}

.timer-display {
  font-size: 1.5rem;
  font-weight: bold;
  color: #3498db;
  margin-bottom: 0.5rem;
}

.timer-display.warning {
  color: #e74c3c;
}

.timer-progress {
  height: 8px;
  background: #ecf0f1;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: #3498db;
  transition: width 1s ease;
}

.test-start {
  display: flex;
  justify-content: center;
}

.start-card {
  background: white;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  text-align: center;
  max-width: 500px;
}

.start-card h2 {
  color: #2c3e50;
  margin-bottom: 1rem;
}

.test-rules {
  text-align: left;
  margin: 2rem 0;
  padding-left: 1rem;
}

.test-rules li {
  margin-bottom: 0.5rem;
  color: #7f8c8d;
}

.progress-indicator {
  background: white;
  padding: 1rem 2rem;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.question-progress {
  height: 6px;
  background: #ecf0f1;
  border-radius: 3px;
  margin-top: 0.5rem;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #27ae60;
  transition: width 0.3s ease;
}

.question-card {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.question-header h3 {
  color: #2c3e50;
  margin: 0;
}

.question-points {
  background: #3498db;
  color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.9rem;
}

.question-text {
  font-size: 1.2rem;
  color: #2c3e50;
  margin-bottom: 2rem;
  line-height: 1.6;
}

.answers-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.answer-option {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.answer-option:hover {
  background: #e3f2fd;
  border-color: #3498db;
}

.answer-option input {
  margin: 0;
  margin-top: 2px;
}

.answer-option label {
  flex: 1;
  cursor: pointer;
  color: #2c3e50;
  line-height: 1.5;
}

.text-answer-section {
  margin-top: 1rem;
}

.text-answer-input {
  width: 100%;
  min-height: 100px;
  padding: 1rem;
  border: 2px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  font-family: inherit;
  resize: vertical;
}

.text-answer-input:focus {
  outline: none;
  border-color: #3498db;
}

.test-completion {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  text-align: center;
}

.completion-info {
  margin-bottom: 2rem;
  color: #7f8c8d;
}

.test-result {
  display: flex;
  justify-content: center;
}

.result-card {
  background: white;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  text-align: center;
  max-width: 500px;
}

.result-card h1 {
  color: #27ae60;
  margin-bottom: 2rem;
}

.score-display {
  margin-bottom: 2rem;
}

.score-circle {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 150px;
  height: 150px;
  border: 8px solid #27ae60;
  border-radius: 50%;
  background: #f8fff8;
}

.score-number {
  font-size: 3rem;
  font-weight: bold;
  color: #27ae60;
}

.score-total {
  color: #7f8c8d;
}

.result-details {
  text-align: left;
  margin-bottom: 2rem;
}

.result-details p {
  margin-bottom: 0.5rem;
  color: #7f8c8d;
}

.result-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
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

.btn-large {
  padding: 1rem 2rem;
  font-size: 1.2rem;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-success {
  background: #27ae60;
  color: white;
}

.btn-success:hover {
  background: #219a52;
  transform: translateY(-2px);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

@media (max-width: 768px) {
  .test-taking {
    padding: 10px;
  }

  .test-header, .question-card, .start-card, .result-card {
    padding: 1.5rem;
  }

  .test-meta {
    flex-direction: column;
    gap: 0.5rem;
  }

  .question-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .result-actions {
    flex-direction: column;
  }
}
</style>