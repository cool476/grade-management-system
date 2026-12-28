<template>
  <el-row :gutter="16" v-loading="loading">
    <el-col :xs="24" :sm="12" :md="8" v-for="c in list" :key="c.id">
      <el-card shadow="hover" class="course-card">
        <div class="course-name">{{ c.courseName }}</div>
        <div class="course-meta">
          <span>课程代码：{{ c.courseCode }}</span>
          <span>学分：{{ c.credit }}</span>
          <span>学时：{{ c.hours }}</span>
        </div>
        <div class="course-meta">
          <el-tag :type="c.courseType === '必修' ? 'danger' : 'info'">{{ c.courseType }}</el-tag>
          <el-tag type="warning">{{ c.semester }}</el-tag>
          <el-tag type="success">{{ c.majorName }}</el-tag>
        </div>
        <el-button type="primary" plain class="entry-btn" @click="goScores(c.id)">录入成绩</el-button>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { myCourses } from '../../api/score'

const router = useRouter()
const list = ref([])
const loading = ref(false)

function goScores(courseId) {
  router.push({ path: '/teacher/scores', query: { courseId } })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await myCourses()
    list.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.course-card { margin-bottom: 16px; }
.course-name { font-size: 17px; font-weight: bold; color: #1f2d3d; margin-bottom: 10px; }
.course-meta { display: flex; gap: 10px; flex-wrap: wrap; color: #606266; font-size: 13px; margin-bottom: 8px; }
.entry-btn { margin-top: 10px; }
</style>
