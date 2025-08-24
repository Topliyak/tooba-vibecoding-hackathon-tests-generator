<template>
  <div class="tests-view">
    <div class="container">
      <div class="page-header">
        <h2>Тесты</h2>
        <p>Список доступных тестов и заданий</p>
      </div>
      
      <TestList />
    </div>
  </div>
</template>

<script>
import TestList from '@/components/Tests/TestList.vue'

export default {
  name: 'TestsView',
  components: {
    TestList
  }
}
</script>

<style scoped>
.tests-view {
  padding: 2rem 0;
}
</style>
