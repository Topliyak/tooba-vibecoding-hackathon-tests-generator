import MockApiService from './mockApi.js'

// Реальный API сервис (ваш существующий код)
class RealApiService {
    constructor() {
        this.baseURL = import.meta.env.VUE_APP_API_URL || 'http://localhost:8000'
        this.token = localStorage.getItem('authToken')
    }

    setToken(token) {
        this.token = token
        localStorage.setItem('authToken', token)
    }

    clearToken() {
        this.token = null
        localStorage.removeItem('authToken')
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseURL}${endpoint}`

        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...(this.token && { 'Authorization': `Bearer ${this.token}` }),
                ...options.headers
            },
            ...options
        }

        try {
            const response = await fetch(url, config)

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`)
            }

            return await response.json()
        } catch (error) {
            console.error('API request failed:', error)
            throw error
        }
    }

    // Все ваши существующие методы API...
    async login(credentials) {
        return this.request('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify(credentials)
        })
    }

    async register(userData) {
        return this.request('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify(userData)
        })
    }

    async getLecturerLectures() {
        return this.request('/api/lecturer/lectures')
    }

    async createLecture(lectureData) {
        return this.request('/api/lecturer/lectures', {
            method: 'POST',
            body: JSON.stringify(lectureData)
        })
    }

    async getLecture(id) {
        return this.request(`/api/lecturer/lectures/${id}`)
    }

    async updateLecture(id, lectureData) {
        return this.request(`/api/lecturer/lectures/${id}`, {
            method: 'PUT',
            body: JSON.stringify(lectureData)
        })
    }

    async uploadLectureFiles(id, formData) {
        return this.request(`/api/lecturer/lectures/${id}/files`, {
            method: 'POST',
            body: formData,
            headers: {}
        })
    }

    async generateLectureSummary(id) {
        return this.request(`/api/lecturer/lectures/${id}/generate-summary`, {
            method: 'POST'
        })
    }

    async getLecturerTests() {
        return this.request('/api/lecturer/tests')
    }

    async createTest(testData) {
        return this.request('/api/lecturer/tests', {
            method: 'POST',
            body: JSON.stringify(testData)
        })
    }

    async getTest(id) {
        return this.request(`/api/lecturer/tests/${id}`)
    }

    async updateTest(id, testData) {
        return this.request(`/api/lecturer/tests/${id}`, {
            method: 'PUT',
            body: JSON.stringify(testData)
        })
    }

    async deleteTest(id) {
        return this.request(`/api/lecturer/tests/${id}`, {
            method: 'DELETE'
        })
    }
}

// Переключатель между моковым и реальным API
const USE_MOCK_API = import.meta.env.VUE_APP_USE_MOCK_API === 'true' || !import.meta.env.VUE_APP_API_URL

const apiService = USE_MOCK_API ? MockApiService : new RealApiService()

console.log(`🔧 Используется ${USE_MOCK_API ? 'МОКОВЫЙ' : 'РЕАЛЬНЫЙ'} API`)

export default apiService