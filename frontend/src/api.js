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
  loginPartner: (data) => request('/auth/login/partner', { method: 'POST', body: JSON.stringify(data) }),
  registerPartner: (data) => request('/auth/register/partner', { method: 'POST', body: JSON.stringify(data) }),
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

  lockSeats: (data) => request('/locks', { method: 'POST', body: JSON.stringify(data) }),
  releaseSeats: (data) => request('/locks', { method: 'DELETE', body: JSON.stringify(data) }),
  getSeatAvailability: (showId) => request(`/locks/show/${showId}`),
  getLockedSeats: (showId) => request(`/locks/show/${showId}/locked`),

  createBooking: (data) => request('/bookings', { method: 'POST', body: JSON.stringify(data) }),
  confirmBooking: (id, paymentId) => request(`/bookings/${id}/confirm?paymentId=${paymentId}`, { method: 'PUT' }),
  cancelBooking: (id) => request(`/bookings/${id}/cancel`, { method: 'PUT' }),
  getBooking: (id) => request(`/bookings/${id}`),
  getUserBookings: () => request('/bookings/user'),

  getSmartSearch: (query) => request('/search', { method: 'POST', body: JSON.stringify({ query }) }),

  getAdminDashboard: () => request('/admin/dashboard'),
  getAdminMovies: () => request('/admin/movies'),
  createAdminMovie: (data) => request('/admin/movies', { method: 'POST', body: JSON.stringify(data) }),
  updateAdminMovie: (id, data) => request(`/admin/movies/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteAdminMovie: (id) => request(`/admin/movies/${id}`, { method: 'DELETE' }),
  getAdminTheatres: () => request('/admin/theatres'),
  getAdminScreens: () => request('/admin/screens'),
  getAdminShows: () => request('/admin/shows'),
  getAdminPartners: () => request('/admin/partners'),
  verifyAdminPartner: (id) => request(`/admin/partners/${id}/verify`, { method: 'PUT' }),
  createAdminPartner: (data) => request('/admin/partners', { method: 'POST', body: JSON.stringify(data) }),
  getAdminBookings: () => request('/admin/bookings'),

  getPartnerDashboard: () => request('/partner/dashboard'),
  getPartnerTheatres: () => request('/partner/theatres'),
  getPartnerScreens: () => request('/partner/screens'),
  getPartnerShows: () => request('/partner/shows'),
  getPartnerBookings: () => request('/partner/bookings'),
};
