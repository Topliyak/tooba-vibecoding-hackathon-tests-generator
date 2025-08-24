<template>
  <div class="lectures-view">
    <div class="container">
      <div class="page-header">
        <h2>Лекции</h2>
        <p>Список доступных учебных материалов</p>
        <button 
          v-if="authStore.userType === 'lecturer'" 
          class="btn btn-primary"
          @click="createNewLecture"
        >
          + Новая лекция
        </button>
      </div>
      
      <LectureList />
    </div>
  </div>
</template>

<script>
import LectureList from '@/components/Lectures/LectureList.vue'
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'LecturesView',
  components: {
    LectureList
  },
  setup() {
    const authStore = useAuthStore()
    return { authStore }
  },
  methods: {
    createNewLecture() {
      this.$router.push({ name: 'lecture-edit' })
    }
  }
}
</script>
