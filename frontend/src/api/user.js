import request from './request'

export const userApi = {
  favorites: (params) => request.get('/user/favorites', { params }),
  favoriteIds: () => request.get('/user/favorites/ids'),
  addFavorite: (type, id) => request.post(`/user/favorites/${type}/${id}`),
  removeFavorite: (type, id) => request.delete(`/user/favorites/${type}/${id}`),

  history: (params) => request.get('/user/history', { params }),
  clearHistory: () => request.delete('/user/history'),

  playlists: () => request.get('/user/playlists'),
  createPlaylist: (data) => request.post('/user/playlists', data),
  playlistDetail: (id) => request.get(`/user/playlists/${id}`),
  updatePlaylist: (id, data) => request.put(`/user/playlists/${id}`, data),
  deletePlaylist: (id) => request.delete(`/user/playlists/${id}`),
  addSongToPlaylist: (id, songId) => request.post(`/user/playlists/${id}/songs/${songId}`),
  removeSongFromPlaylist: (id, songId) => request.delete(`/user/playlists/${id}/songs/${songId}`),

  updateProfile: (data) => request.put('/user/profile', data),
  changePassword: (data) => request.put('/user/password', data),

  rate: (songId, score) => request.put(`/user/songs/${songId}/rating`, { score }),
  getRating: (songId) => request.get(`/user/songs/${songId}/rating`),
  removeRating: (songId) => request.delete(`/user/songs/${songId}/rating`),

  createComment: (songId, data) => request.post(`/user/songs/${songId}/comments`, data),
  deleteComment: (id) => request.delete(`/user/comments/${id}`),
  toggleCommentLike: (id) => request.post(`/user/comments/${id}/like`),

  messages: (params) => request.get('/user/messages', { params }),
  unreadMessageCount: () => request.get('/user/messages/unread-count'),
  markMessageRead: (id) => request.patch(`/user/messages/${id}/read`),
  markAllMessagesRead: () => request.patch('/user/messages/read-all')
}
