import request from './request'

export const adminApi = {
  upload: (file, type) => {
    const form = new FormData()
    form.append('file', file)
    return request.post('/admin/files/upload', form, { params: { type } })
  },

  songs: (params) => request.get('/admin/songs', { params }),
  song: (id) => request.get(`/admin/songs/${id}`),
  createSong: (data) => request.post('/admin/songs', data),
  updateSong: (id, data) => request.put(`/admin/songs/${id}`, data),
  updateSongStatus: (id, status) => request.patch(`/admin/songs/${id}/status`, null, { params: { status } }),
  deleteSong: (id) => request.delete(`/admin/songs/${id}`),

  artists: (params) => request.get('/admin/artists', { params }),
  createArtist: (data) => request.post('/admin/artists', data),
  updateArtist: (id, data) => request.put(`/admin/artists/${id}`, data),
  deleteArtist: (id) => request.delete(`/admin/artists/${id}`),

  albums: (params) => request.get('/admin/albums', { params }),
  createAlbum: (data) => request.post('/admin/albums', data),
  updateAlbum: (id, data) => request.put(`/admin/albums/${id}`, data),
  deleteAlbum: (id) => request.delete(`/admin/albums/${id}`),

  comments: (params) => request.get('/admin/comments', { params }),
  auditComment: (id, status) => request.patch(`/admin/comments/${id}/status`, null, { params: { status } }),
  deleteComment: (id) => request.delete(`/admin/comments/${id}`),

  users: (params) => request.get('/admin/users', { params }),
  updateUserStatus: (id, status) => request.patch(`/admin/users/${id}/status`, null, { params: { status } }),

  banners: () => request.get('/admin/banners'),
  createBanner: (data) => request.post('/admin/banners', data),
  updateBanner: (id, data) => request.put(`/admin/banners/${id}`, data),
  deleteBanner: (id) => request.delete(`/admin/banners/${id}`)
}
