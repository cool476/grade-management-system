import request from './request'

export const listCourses = (params) => request.get('/courses', { params })
export const addCourse = (data) => request.post('/courses', data)
export const updateCourse = (data) => request.put('/courses', data)
export const deleteCourse = (id) => request.delete(`/courses/${id}`)
