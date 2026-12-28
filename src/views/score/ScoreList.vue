<template>
  <el-card>
    <div class="toolbar">
      <el-select v-model="query.courseId" placeholder="课程" clearable style="width: 220px" @change="load">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="学号/姓名/课程" clearable style="width: 200px" @keyup.enter="load" @clear="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
    </div>

    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="110" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="courseName" label="课程" width="180" />
      <el-table-column prop="usualScore" label="平时" width="90" />
      <el-table-column prop="finalScore" label="期末" width="90" />
      <el-table-column label="总评" width="100">
        <template #default="{ row }">
          <el-tag :type="scoreType(row.totalScore)">{{ row.totalScore }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="gradePoint" label="绩点" width="80" />
      <el-table-column prop="rank" label="排名" width="80" />
      <el-table-column prop="semester" label="学期" width="140" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { listScores } from '../../api/score'
import { listCourses } from '../../api/course'

const list = ref([])
const courses = ref([])
const loading = ref(false)
const query = ref({ courseId: null, keyword: '' })

function scoreType(score) {
  if (score >= 90) return 'success'
  if (score >= 60) return 'primary'
  return 'danger'
}

async function load() {
  loading.value = true
  try {
    const res = await listScores(query.value)
    list.value = res.data
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const c = await listCourses()
  courses.value = c.data
  load()
})
</script>
