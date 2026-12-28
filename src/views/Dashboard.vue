<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col :xs="12" :sm="8" :md="4" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="intro">
      <h3>系统说明</h3>
      <p>本系统面向高校教学场景，支持管理员、教师、学生三类角色：</p>
      <ul>
        <li>管理员：维护专业、班级、教师、学生、课程等基础数据，查询全部成绩与统计概览；</li>
        <li>教师：查看本人授课课程，录入与修改平时成绩、期末成绩；</li>
        <li>学生：查看个人成绩、学分、平均分、绩点（GPA）与课程排名。</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getDashboard } from '../api/score'

const data = ref({})

const cards = computed(() => [
  { label: '学生人数', value: data.value.studentCount ?? '-', color: '#409eff' },
  { label: '教师人数', value: data.value.teacherCount ?? '-', color: '#67c23a' },
  { label: '课程门数', value: data.value.courseCount ?? '-', color: '#e6a23c' },
  { label: '成绩记录', value: data.value.scoreCount ?? '-', color: '#909399' },
  { label: '平均分', value: data.value.averageScore ?? '-', color: '#f56c6c' },
  { label: '及格率(%)', value: data.value.passRate ?? '-', color: '#67c23a' }
])

onMounted(async () => {
  const res = await getDashboard()
  data.value = res.data
})
</script>

<style scoped>
.stat-card { text-align: center; margin-bottom: 16px; }
.stat-label { color: #909399; font-size: 13px; }
.stat-value { font-size: 26px; font-weight: bold; margin-top: 8px; }
.intro p, .intro li { color: #606266; line-height: 1.9; }
</style>
