import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import LecturesView from '@/views/LecturesView.vue'
import TestsView from '@/views/TestsView.vue'
import LectureEdit from '@/components/Lectures/LectureEdit.vue'

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView
  },
  {
    path: '/lectures',
    name: 'lectures',
    component: LecturesView
  },
  {
    path: '/tests',
    name: 'tests',
    component: TestsView
  },
  {
    path: '/lectures/edit/:id?',
    name: 'lecture-edit',
    component: LectureEdit,
    props: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
