<template>
  <div v-loading="loading">
    <el-row :gutter="16">
      <el-col :xs="12" :sm="8" :md="4" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <el-table :data="overview.list" border stripe>
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" width="180" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="courseType" label="类型" width="90" />
        <el-table-column prop="semester" label="学期" width="140" />
        <el-table-column prop="usualScore" label="平时" width="90" />
        <el-table-column prop="finalScore" label="期末" width="90" />
        <el-table-column label="总评" width="100">
          <template #default="{ row }">
            <el-tag :type="row.totalScore >= 60 ? 'primary' : 'danger'">{{ row.totalScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="80" />
        <el-table-column prop="rank" label="课程排名" width="90" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { myOverview } from '../../api/score'

const overview = ref({ list: [] })
const loading = ref(false)

const cards = computed(() => [
  { label: '已修学分', value: overview.value.totalCredit ?? '-', color: '#409eff' },
  { label: '平均分', value: overview.value.averageScore ?? '-', color: '#67c23a' },
  { label: 'GPA', value: overview.value.gpa ?? '-', color: '#e6a23c' },
  { label: '不及格门数', value: overview.value.failCount ?? '-', color: '#f56c6c' },
  { label: '最高分', value: overview.value.maxScore ?? '-', color: '#67c23a' },
  { label: '最低分', value: overview.value.minScore ?? '-', color: '#909399' }
])

onMounted(async () => {
  loading.value = true
  try {
    const res = await myOverview()
    overview.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.stat-card { text-align: center; margin-bottom: 16px; }
.stat-label { color: #909399; font-size: 13px; }
.stat-value { font-size: 24px; font-weight: bold; margin-top: 8px; }
.table-card { margin-top: 4px; }
</style>
