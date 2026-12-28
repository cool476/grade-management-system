import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '系统概览' } },
      { path: 'majors', name: 'MajorList', component: () => import('../views/major/MajorList.vue'), meta: { title: '专业管理', roles: ['ADMIN'] } },
      { path: 'clazzes', name: 'ClazzList', component: () => import('../views/clazz/ClazzList.vue'), meta: { title: '班级管理', roles: ['ADMIN'] } },
      { path: 'teachers', name: 'TeacherList', component: () => import('../views/teacher/TeacherList.vue'), meta: { title: '教师管理', roles: ['ADMIN'] } },
      { path: 'students', name: 'StudentList', component: () => import('../views/student/StudentList.vue'), meta: { title: '学生管理', roles: ['ADMIN'] } },
      { path: 'courses', name: 'CourseList', component: () => import('../views/course/CourseList.vue'), meta: { title: '课程管理', roles: ['ADMIN'] } },
      { path: 'scores', name: 'ScoreList', component: () => import('../views/score/ScoreList.vue'), meta: { title: '成绩查询', roles: ['ADMIN'] } },
      { path: 'teacher/courses', name: 'TeacherCourses', component: () => import('../views/teacher/TeacherCourses.vue'), meta: { title: '我的课程', roles: ['TEACHER'] } },
      { path: 'teacher/scores', name: 'TeacherScores', component: () => import('../views/teacher/TeacherScores.vue'), meta: { title: '成绩录入', roles: ['TEACHER'] } },
      { path: 'student/scores', name: 'MyScores', component: () => import('../views/student/MyScores.vue'), meta: { title: '我的成绩', roles: ['STUDENT'] } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.public) {
    next()
    return
  }
  if (!userStore.token) {
    next('/login')
    return
  }
  if (!userStore.profile) {
    userStore.fetchProfile().then(() => checkRole()).catch(() => next('/login'))
  } else {
    checkRole()
  }

  function checkRole() {
    const roles = to.meta.roles
    if (roles && !roles.includes(userStore.role)) {
      next('/dashboard')
    } else {
      next()
    }
  }
})

export default router
