// Моковые данные для тестирования
const MOCK_DELAY = 800 // имитация задержки сети

// Моковые данные
let mockLectures = [
    {
        id: 1,
        title: 'Введение в Vue.js',
        description: 'Основы фреймворка Vue.js и его экосистемы',
        created_at: '2024-01-15',
        status: 'published',
        summary: 'Vue.js — это прогрессивный JavaScript-фреймворк для создания пользовательских интерфейсов.\n\n**Основные концепции:**\n• Реактивность данных\n• Компонентная архитектура\n• Директивы и шаблоны\n\n**Преимущества Vue.js:**\n• Простота изучения\n• Гибкость\n• Высокая производительность\n\nVue.js отлично подходит как для небольших проектов, так и для крупных приложений.',
        files: [
            { id: 1, name: 'vue-basics.pdf', filename: 'vue-basics.pdf', size: 2048576 },
            { id: 2, name: 'vue-presentation.pptx', filename: 'vue-presentation.pptx', size: 5242880 }
        ]
    },
    {
        id: 2,
        title: 'Компоненты Vue',
        description: 'Создание и использование компонентов',
        created_at: '2024-01-20',
        status: 'published',
        summary: null,
        files: [
            { id: 3, name: 'components-guide.pdf', filename: 'components-guide.pdf', size: 1524288 }
        ]
    },
    {
        id: 3,
        title: 'Управление состоянием',
        description: 'Использование Pinia для управления состоянием',
        created_at: '2024-01-25',
        status: 'draft',
        summary: null,
        files: []
    }
]

let mockTests = [
    {
        id: 1,
        title: 'Тест по основам Vue.js',
        description: 'Проверка базовых знаний фреймворка Vue',
        created_at: '2024-01-16',
        status: 'published',
        time_limit: 30,
        max_score: 10,
        questions_count: 5,
        questions: [
            {
                id: 1,
                text: 'Что такое Vue.js?',
                type: 'single',
                points: 2,
                answers: [
                    { id: 1, text: 'JavaScript библиотека', is_correct: false },
                    { id: 2, text: 'Прогрессивный JavaScript фреймворк', is_correct: true },
                    { id: 3, text: 'CSS фреймворк', is_correct: false },
                    { id: 4, text: 'База данных', is_correct: false }
                ]
            },
            {
                id: 2,
                text: 'Какие из перечисленных являются директивами Vue.js?',
                type: 'multiple',
                points: 3,
                answers: [
                    { id: 5, text: 'v-if', is_correct: true },
                    { id: 6, text: 'v-for', is_correct: true },
                    { id: 7, text: 'v-class', is_correct: false },
                    { id: 8, text: 'v-show', is_correct: true }
                ]
            },
            {
                id: 3,
                text: 'Как называется система управления состоянием, рекомендуемая для Vue 3?',
                type: 'text',
                points: 2,
                correct_answer: 'Pinia'
            },
            {
                id: 4,
                text: 'Vue.js использует виртуальный DOM',
                type: 'single',
                points: 1,
                answers: [
                    { id: 9, text: 'Да', is_correct: true },
                    { id: 10, text: 'Нет', is_correct: false }
                ]
            },
            {
                id: 5,
                text: 'Какой метод используется для создания Vue приложения?',
                type: 'text',
                points: 2,
                correct_answer: 'createApp'
            }
        ]
    },
    {
        id: 2,
        title: 'Компоненты и props',
        description: 'Тест на работу с компонентами и пропсами',
        created_at: '2024-01-22',
        status: 'published',
        time_limit: 45,
        max_score: 15,
        questions_count: 6,
        questions: []
    }
]

let mockUsers = [
    {
        id: 1,
        name: 'Анна Преподаватель',
        email: 'teacher@example.com',
        type: 'lecturer'
    },
    {
        id: 2,
        name: 'Иван Студент',
        email: 'student@example.com',
        type: 'student'
    }
]

// Помощная функция для имитации задержки
const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms))

// Моковый API сервис
class MockApiService {
    constructor() {
        this.token = localStorage.getItem('authToken')
        this.currentUser = null
    }

    setToken(token) {
        this.token = token
        localStorage.setItem('authToken', token)
    }

    clearToken() {
        this.token = null
        this.currentUser = null
        localStorage.removeItem('authToken')
    }

    // Авторизация
    async login(credentials) {
        await delay(MOCK_DELAY)

        // Простая проверка логина
        const user = mockUsers.find(u => u.email === credentials.email)
        if (!user) {
            throw new Error('Пользователь не найден')
        }

        this.currentUser = user
        const token = 'mock_token_' + user.id + '_' + Date.now()

        return {
            token,
            user
        }
    }

    async register(userData) {
        await delay(MOCK_DELAY)

        const newUser = {
            id: mockUsers.length + 1,
            ...userData
        }
        mockUsers.push(newUser)

        return { message: 'Пользователь зарегистрирован', user: newUser }
    }

    // Лекции
    async getLecturerLectures() {
        await delay(MOCK_DELAY)
        return { data: mockLectures }
    }

    async createLecture(lectureData) {
        await delay(MOCK_DELAY)

        const newLecture = {
            id: mockLectures.length + 1,
            ...lectureData,
            created_at: new Date().toISOString().split('T')[0],
            files: []
        }
        mockLectures.push(newLecture)

        return { data: newLecture, id: newLecture.id }
    }

    async getLecture(id) {
        await delay(MOCK_DELAY)

        const lecture = mockLectures.find(l => l.id == id)
        if (!lecture) {
            throw new Error('Лекция не найдена')
        }

        return { data: lecture }
    }

    async updateLecture(id, lectureData) {
        await delay(MOCK_DELAY)

        const index = mockLectures.findIndex(l => l.id == id)
        if (index === -1) {
            throw new Error('Лекция не найдена')
        }

        mockLectures[index] = { ...mockLectures[index], ...lectureData }
        return { data: mockLectures[index] }
    }

    async uploadLectureFiles(id, formData) {
        await delay(MOCK_DELAY * 2) // загрузка файлов дольше

        const lecture = mockLectures.find(l => l.id == id)
        if (!lecture) {
            throw new Error('Лекция не найдена')
        }

        // Имитируем добавление файлов
        const newFiles = []
        for (let i = 0; i < 2; i++) { // имитируем 2 файла
            newFiles.push({
                id: Date.now() + i,
                name: `uploaded_file_${i + 1}.pdf`,
                filename: `uploaded_file_${i + 1}.pdf`,
                size: Math.floor(Math.random() * 5000000) + 100000
            })
        }

        lecture.files = [...(lecture.files || []), ...newFiles]
        return { data: newFiles }
    }

    async generateLectureSummary(id) {
        await delay(MOCK_DELAY * 3) // генерация дольше

        const lecture = mockLectures.find(l => l.id == id)
        if (!lecture) {
            throw new Error('Лекция не найдена')
        }

        const mockSummary = `**Конспект лекции: ${lecture.title}**

**Ключевые темы:**
• Введение в основные концепции
• Практические примеры использования  
• Лучшие практики разработки

**Основные выводы:**
Данная лекция охватывает фундаментальные аспекты темы и предоставляет студентам необходимые знания для дальнейшего изучения.

**Рекомендации для изучения:**
1. Изучить приложенные материалы
2. Выполнить практические задания
3. Пройти тестирование

*Конспект автоматически сгенерирован на основе материалов лекции*`

        lecture.summary = mockSummary

        return { summary: mockSummary }
    }

    // Тесты
    async getLecturerTests() {
        await delay(MOCK_DELAY)
        return { data: mockTests }
    }

    async createTest(testData) {
        await delay(MOCK_DELAY)

        const newTest = {
            id: mockTests.length + 1,
            ...testData,
            created_at: new Date().toISOString().split('T')[0],
            questions_count: testData.questions ? testData.questions.length : 0
        }
        mockTests.push(newTest)

        return { data: newTest, id: newTest.id }
    }

    async getTest(id) {
        await delay(MOCK_DELAY)

        const test = mockTests.find(t => t.id == id)
        if (!test) {
            throw new Error('Тест не найден')
        }

        return { data: test }
    }

    async updateTest(id, testData) {
        await delay(MOCK_DELAY)

        const index = mockTests.findIndex(t => t.id == id)
        if (index === -1) {
            throw new Error('Тест не найден')
        }

        const updatedTest = {
            ...mockTests[index],
            ...testData,
            questions_count: testData.questions ? testData.questions.length : mockTests[index].questions_count
        }
        mockTests[index] = updatedTest

        return { data: updatedTest }
    }

    async deleteTest(id) {
        await delay(MOCK_DELAY)

        const index = mockTests.findIndex(t => t.id == id)
        if (index === -1) {
            throw new Error('Тест не найден')
        }

        mockTests.splice(index, 1)
        return { message: 'Тест удален' }
    }
}

export default new MockApiService()