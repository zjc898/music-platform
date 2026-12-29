import request from './request'

export const publicApi = {
  songs: (params) => request.get('/public/songs', { params }),
  song: (id) => request.get(`/public/songs/${id}`),
  playSong: (id, playDuration) =>
    request.post(`/public/songs/${id}/play`, playDuration == null ? undefined : { playDuration }),
  artists: () => request.get('/public/artists'),
  albums: (artistId) => request.get('/public/albums', { params: artistId ? { artistId } : {} }),
  genres: () => request.get('/public/genres'),
  banners: () => request.get('/public/banners'),
  comments: (songId, params) => request.get(`/public/songs/${songId}/comments`, { params })
}
