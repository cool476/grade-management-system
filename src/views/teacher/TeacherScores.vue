<template>
  <el-card>
    <div class="toolbar">
      <span>选择课程：</span>
      <el-select v-model="courseId" placeholder="请选择课程" style="width: 260px" @change="load">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
    </div>

    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="110" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column label="平时成绩" width="150">
        <template #default="{ row }">
          <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1" size="small" />
        </template>
      </el-table-column>
      <el-table-column label="期末成绩" width="150">
        <template #default="{ row }">
          <el-input-number v-model="row.finalScore" :min="0" :max="100" :precision="1" size="small" />
        </template>
      </el-table-column>
      <el-table-column label="总评" width="100">
        <template #default="{ row }">
          <el-tag :type="row.totalScore >= 60 ? 'primary' : 'danger'">{{ row.totalScore ?? '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="gradePoint" label="绩点" width="80" />
      <el-table-column prop="rank" label="排名" width="80" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="onSave(row)">保存</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { myCourses, teacherScores, saveScore } from '../../api/score'

const route = useRoute()
const courses = ref([])
const list = ref([])
const courseId = ref(null)
const loading = ref(false)

async function load() {
  if (!courseId.value) return
  loading.value = true
  try {
    const res = await teacherScores(courseId.value)
    list.value = res.data
  } finally {
    loading.value = false
  }
}

async function onSave(row) {
  await saveScore({
    studentId: row.studentId,
    courseId: courseId.value,
    usualScore: row.usualScore,
    finalScore: row.finalScore,
    semester: row.semester
  })
  ElMessage.success('成绩已保存')
  load()
}

onMounted(async () => {
  const res = await myCourses()
  courses.value = res.data
  if (route.query.courseId) {
    courseId.value = Number(route.query.courseId)
    load()
  }
})
</script>
