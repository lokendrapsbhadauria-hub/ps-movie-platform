const BASE = '/api/v1';

async function request(path, options = {}) {
  const token = localStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${BASE}${path}`, { ...options, headers });
  const text = await res.text();
  const json = text ? JSON.parse(text) : {};
  if (res.status === 401 || res.status === 403) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.dispatchEvent(new Event('auth-change'));
  }
  if (!res.ok) throw new Error(json.error || json.message || 'Request failed');
  return json;
}

export const api = {
  register: (data) => request('/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  login: (data) => request('/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  profile: (userId) => request(`/auth/profile?userId=${userId}`),

  getMovies: (page = 0, size = 20) => request(`/movies?page=${page}&size=${size}`),
  getActiveMovies: () => request('/movies/active'),
  getMovie: (id) => request(`/movies/${id}`),
  getMoviesByCity: (cityId) => request(`/movies/city/${cityId}`),

  getTheatresByCity: (cityId) => request(`/theatres/city/${cityId}`),
  getTheatresByMovie: (cityId, movieId) => request(`/theatres/city/${cityId}/movie/${movieId}`),

  getShow: (id) => request(`/shows/${id}`),
  getShows: (movieId, cityId, date) => {
    let path = `/shows/movie/${movieId}/city/${cityId}`;
    if (date) path += `/date/${date}`;
    return request(path);
  },

  createBooking: (data) => request('/bookings', { method: 'POST', body: JSON.stringify(data) }),
  confirmBooking: (id, paymentId) => request(`/bookings/${id}/confirm?paymentId=${paymentId}`, { method: 'PUT' }),
  cancelBooking: (id) => request(`/bookings/${id}/cancel`, { method: 'PUT' }),
  getBooking: (id) => request(`/bookings/${id}`),
  getUserBookings: () => request('/bookings/user'),
};
