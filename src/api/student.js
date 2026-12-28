import request from './request'

export const listStudents = (params) => request.get('/students', { params })
export const addStudent = (data) => request.post('/students', data)
export const updateStudent = (data) => request.put('/students', data)
export const deleteStudent = (id) => request.delete(`/students/${id}`)
