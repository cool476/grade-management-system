<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="logo">
        <span v-if="!collapsed">成绩管理系统</span>
        <span v-else>成绩</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="collapsed"
        router
        background-color="#1f2d3d"
        text-color="#cfd8dc"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <span class="page-title">{{ $route.meta.title }}</span>
        </div>
        <div class="header-right">
          <el-tag :type="roleTagType" effect="plain">{{ roleText }}</el-tag>
          <span class="username">{{ userStore.realName }}</span>
          <el-button size="small" plain @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)

const allMenus = [
  { path: '/dashboard', title: '系统概览', icon: 'Odometer', roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/majors', title: '专业管理', icon: 'Collection', roles: ['ADMIN'] },
  { path: '/clazzes', title: '班级管理', icon: 'School', roles: ['ADMIN'] },
  { path: '/teachers', title: '教师管理', icon: 'User', roles: ['ADMIN'] },
  { path: '/students', title: '学生管理', icon: 'UserFilled', roles: ['ADMIN'] },
  { path: '/courses', title: '课程管理', icon: 'Notebook', roles: ['ADMIN'] },
  { path: '/scores', title: '成绩查询', icon: 'Document', roles: ['ADMIN'] },
  { path: '/teacher/courses', title: '我的课程', icon: 'Reading', roles: ['TEACHER'] },
  { path: '/teacher/scores', title: '成绩录入', icon: 'EditPen', roles: ['TEACHER'] },
  { path: '/student/scores', title: '我的成绩', icon: 'Tickets', roles: ['STUDENT'] }
]

const menus = computed(() => allMenus.filter((m) => m.roles.includes(userStore.role)))

const roleText = computed(() => {
  const map = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }
  return map[userStore.role] || ''
})

const roleTagType = computed(() => {
  const map = { ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }
  return map[userStore.role] || 'info'
})

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100%; }
.aside { background: #1f2d3d; transition: width 0.2s; }
.logo {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.collapse-btn { font-size: 18px; cursor: pointer; }
.page-title { font-size: 16px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 12px; }
.username { font-size: 14px; }
.main { background: #f5f7fa; padding: 16px; }
</style>
