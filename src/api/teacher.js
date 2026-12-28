import request from './request'

export const listTeachers = (params) => request.get('/teachers', { params })
export const addTeacher = (data) => request.post('/teachers', data)
export const updateTeacher = (data) => request.put('/teachers', data)
