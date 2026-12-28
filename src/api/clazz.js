import request from './request'

export const listClazzes = (params) => request.get('/clazzes', { params })
export const addClazz = (data) => request.post('/clazzes', data)
export const updateClazz = (data) => request.put('/clazzes', data)
export const deleteClazz = (id) => request.delete(`/clazzes/${id}`)
