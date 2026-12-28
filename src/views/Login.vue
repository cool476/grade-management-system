<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <div class="title">大学成绩管理系统</div>
      <div class="subtitle">Spring Boot 4 + Vue 3</div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" :prefix-icon="Lock" @keyup.enter="onSubmit" />
        </el-form-item>
        <el-button type="primary" class="login-btn" :loading="loading" @click="onSubmit">登 录</el-button>
      </el-form>
      <el-divider>演示账号</el-divider>
      <div class="tips">
        <p>管理员：admin / 123456</p>
        <p>教师：t001 / 123456</p>
        <p>学生：s001 / 123456</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form.value)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #3a526b 100%);
  padding: 16px;
}
.login-card { width: 380px; max-width: 100%; }
.title { text-align: center; font-size: 22px; font-weight: bold; color: #1f2d3d; }
.subtitle { text-align: center; color: #909399; font-size: 13px; margin: 6px 0 20px; }
.login-btn { width: 100%; margin-top: 8px; }
.tips { color: #606266; font-size: 13px; line-height: 1.8; }
.tips p { margin: 0; }
</style>
