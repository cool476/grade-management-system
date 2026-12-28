import request from './request'

export const listMajors = () => request.get('/majors')
export const addMajor = (data) => request.post('/majors', data)
export const updateMajor = (data) => request.put('/majors', data)
export const deleteMajor = (id) => request.delete(`/majors/${id}`)
