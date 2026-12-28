import request from './request'

// 管理员
export const listScores = (params) => request.get('/scores', { params })
export const getDashboard = () => request.get('/dashboard')

// 教师
export const myCourses = () => request.get('/teacher/my-courses')
export const teacherScores = (courseId) => request.get('/teacher/scores', { params: { courseId } })
export const saveScore = (data) => request.post('/teacher/scores', data)

// 学生
export const myOverview = () => request.get('/student/overview')
