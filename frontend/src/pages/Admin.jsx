import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api';

const BASE = '/api/v1';

async function adminRequest(path, options = {}) {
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

const TABS = ['Dashboard', 'Movies', 'Theatres', 'Screens', 'Shows', 'Partners', 'Bookings'];

const EMPTY_MOVIE = {
  title: '',
  description: '',
  durationMinutes: '',
  genre: '',
  languages: '',
  releaseDate: '',
  director: '',
  rating: '',
  posterUrl: '',
};

const styles = {
  page: {
    minHeight: '100vh',
    background: '#1a1a2e',
    color: '#fff',
    padding: '20px',
    fontFamily: "'Segoe UI', Tahoma, Geneva, Verdana, sans-serif",
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '20px',
  },
  headerTitle: {
    fontSize: '24px',
    fontWeight: '700',
  },
  backLink: {
    color: '#e94560',
    textDecoration: 'none',
    fontSize: '14px',
  },
  tabs: {
    display: 'flex',
    gap: '4px',
    marginBottom: '24px',
    flexWrap: 'wrap',
    borderBottom: '2px solid #16213e',
    paddingBottom: '0',
  },
  tab: {
    padding: '10px 20px',
    background: 'transparent',
    color: '#8899aa',
    border: 'none',
    borderBottom: '3px solid transparent',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: '600',
    transition: 'all 0.2s',
    borderRadius: '6px 6px 0 0',
  },
  tabActive: {
    padding: '10px 20px',
    background: '#16213e',
    color: '#e94560',
    border: 'none',
    borderBottom: '3px solid #e94560',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: '600',
    borderRadius: '6px 6px 0 0',
  },
  statsGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))',
    gap: '16px',
    marginBottom: '24px',
  },
  statCard: {
    background: '#16213e',
    borderRadius: '12px',
    padding: '20px',
    textAlign: 'center',
    border: '1px solid #0f3460',
  },
  statValue: {
    fontSize: '32px',
    fontWeight: '700',
    color: '#e94560',
    margin: '0',
  },
  statLabel: {
    fontSize: '13px',
    color: '#8899aa',
    marginTop: '6px',
    textTransform: 'uppercase',
    letterSpacing: '1px',
  },
  tableWrap: {
    background: '#16213e',
    borderRadius: '12px',
    overflow: 'hidden',
    border: '1px solid #0f3460',
  },
  tableToolbar: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '16px 20px',
    borderBottom: '1px solid #0f3460',
    flexWrap: 'wrap',
    gap: '10px',
  },
  tableTitle: {
    fontSize: '18px',
    fontWeight: '600',
    margin: 0,
  },
  btn: {
    padding: '8px 16px',
    borderRadius: '8px',
    border: 'none',
    cursor: 'pointer',
    fontSize: '13px',
    fontWeight: '600',
    transition: 'opacity 0.2s',
  },
  btnPrimary: {
    background: '#e94560',
    color: '#fff',
  },
  btnDanger: {
    background: '#c0392b',
    color: '#fff',
    marginLeft: '6px',
  },
  btnSuccess: {
    background: '#27ae60',
    color: '#fff',
  },
  btnSmall: {
    padding: '5px 10px',
    fontSize: '12px',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse',
  },
  th: {
    padding: '12px 16px',
    textAlign: 'left',
    fontSize: '12px',
    fontWeight: '700',
    color: '#8899aa',
    textTransform: 'uppercase',
    letterSpacing: '0.5px',
    borderBottom: '1px solid #0f3460',
    background: '#0f3460',
  },
  td: {
    padding: '12px 16px',
    fontSize: '14px',
    borderBottom: '1px solid rgba(255,255,255,0.05)',
    color: '#ccd6e0',
  },
  badge: {
    display: 'inline-block',
    padding: '3px 10px',
    borderRadius: '12px',
    fontSize: '12px',
    fontWeight: '600',
  },
  loading: {
    textAlign: 'center',
    padding: '60px 20px',
    color: '#8899aa',
    fontSize: '16px',
  },
  error: {
    background: 'rgba(231,76,60,0.15)',
    color: '#e74c3c',
    padding: '12px 16px',
    borderRadius: '8px',
    marginBottom: '16px',
    fontSize: '14px',
  },
  empty: {
    textAlign: 'center',
    padding: '40px 20px',
    color: '#8899aa',
  },
  overlay: {
    position: 'fixed',
    inset: 0,
    background: 'rgba(0,0,0,0.7)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
  },
  modalOverlay: {
    position: 'fixed',
    inset: 0,
    background: 'rgba(0,0,0,0.7)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
  },
  modal: {
    background: '#16213e',
    borderRadius: '12px',
    padding: '28px',
    width: '90%',
    maxWidth: '520px',
    maxHeight: '85vh',
    overflowY: 'auto',
    border: '1px solid #0f3460',
  },
  modalTitle: {
    fontSize: '20px',
    fontWeight: '700',
    marginBottom: '20px',
  },
  formGroup: {
    marginBottom: '14px',
  },
  label: {
    display: 'block',
    fontSize: '13px',
    fontWeight: '600',
    color: '#8899aa',
    marginBottom: '5px',
  },
  input: {
    width: '100%',
    padding: '10px 12px',
    borderRadius: '8px',
    border: '1px solid #0f3460',
    background: '#1a1a2e',
    color: '#fff',
    fontSize: '14px',
    outline: 'none',
    boxSizing: 'border-box',
  },
  modalActions: {
    display: 'flex',
    gap: '10px',
    justifyContent: 'flex-end',
    marginTop: '20px',
  },
  btnSecondary: {
    background: '#0f3460',
    color: '#fff',
  },
  rowHover: {
    transition: 'background 0.15s',
  },
  scrollTable: {
    overflowX: 'auto',
  },
};

function statusColor(status) {
  switch (status) {
    case 'CONFIRMED': return '#27ae60';
    case 'PENDING': return '#f39c12';
    case 'CANCELLED': return '#e74c3c';
    case 'EXPIRED': return '#95a5a6';
    case 'ACTIVE': return '#27ae60';
    case 'UPCOMING': return '#3498db';
    default: return '#8899aa';
  }
}

function StatCard({ label, value }) {
  return (
    <div style={styles.statCard}>
      <p style={styles.statValue}>{value ?? 0}</p>
      <p style={styles.statLabel}>{label}</p>
    </div>
  );
}

function DataTable({ columns, rows, emptyMessage = 'No data found' }) {
  if (!rows || rows.length === 0) {
    return <div style={styles.empty}><p>{emptyMessage}</p></div>;
  }
  return (
    <div style={styles.scrollTable}>
      <table style={styles.table}>
        <thead>
          <tr>
            {columns.map((col) => (
              <th key={col.key} style={styles.th}>{col.label}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, i) => (
            <tr
              key={row.id || i}
              style={{ ...styles.rowHover, background: i % 2 === 0 ? 'transparent' : 'rgba(255,255,255,0.02)' }}
            >
              {columns.map((col) => (
                <td key={col.key} style={styles.td}>
                  {col.render ? col.render(row) : row[col.key] ?? '-'}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function MovieFormModal({ movie, onClose, onSave }) {
  const [form, setForm] = useState(
    movie ? { ...EMPTY_MOVIE, ...movie, languages: Array.isArray(movie.languages) ? movie.languages.join(', ') : (movie.languages || '') } : { ...EMPTY_MOVIE }
  );
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.title.trim()) {
      setError('Title is required');
      return;
    }
    setSaving(true);
    setError('');
    try {
      const payload = {
        ...form,
        durationMinutes: form.durationMinutes ? Number(form.durationMinutes) : 0,
        rating: form.rating ? Number(form.rating) : 0,
        languages: form.languages
          ? form.languages.split(',').map((l) => l.trim()).filter(Boolean)
          : [],
      };
      if (movie?.id) {
        await adminRequest(`/admin/movies/${movie.id}`, { method: 'PUT', body: JSON.stringify(payload) });
      } else {
        await adminRequest('/admin/movies', { method: 'POST', body: JSON.stringify(payload) });
      }
      onSave();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const inputStyle = { ...styles.input };
  const fieldStyle = { ...styles.formGroup };

  return (
    <div style={styles.overlay} onClick={onClose}>
      <div style={styles.modal} onClick={(e) => e.stopPropagation()}>
        <h2 style={styles.modalTitle}>{movie?.id ? 'Edit Movie' : 'Add Movie'}</h2>
        {error && <div style={styles.error}>{error}</div>}
        <form onSubmit={handleSubmit}>
          <div style={fieldStyle}>
            <label style={styles.label}>Title *</label>
            <input style={inputStyle} value={form.title} onChange={(e) => handleChange('title', e.target.value)} />
          </div>
          <div style={fieldStyle}>
            <label style={styles.label}>Description</label>
            <textarea
              style={{ ...inputStyle, minHeight: '70px', resize: 'vertical' }}
              value={form.description}
              onChange={(e) => handleChange('description', e.target.value)}
            />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div style={fieldStyle}>
              <label style={styles.label}>Duration (min)</label>
              <input style={inputStyle} type="number" value={form.durationMinutes} onChange={(e) => handleChange('durationMinutes', e.target.value)} />
            </div>
            <div style={fieldStyle}>
              <label style={styles.label}>Rating</label>
              <input style={inputStyle} type="number" step="0.1" min="0" max="10" value={form.rating} onChange={(e) => handleChange('rating', e.target.value)} />
            </div>
          </div>
          <div style={fieldStyle}>
            <label style={styles.label}>Genre</label>
            <input style={inputStyle} value={form.genre} onChange={(e) => handleChange('genre', e.target.value)} placeholder="e.g. Action, Thriller" />
          </div>
          <div style={fieldStyle}>
            <label style={styles.label}>Languages</label>
            <input style={inputStyle} value={form.languages} onChange={(e) => handleChange('languages', e.target.value)} placeholder="Comma separated, e.g. English, Hindi" />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div style={fieldStyle}>
              <label style={styles.label}>Release Date</label>
              <input style={inputStyle} type="date" value={form.releaseDate} onChange={(e) => handleChange('releaseDate', e.target.value)} />
            </div>
            <div style={fieldStyle}>
              <label style={styles.label}>Director</label>
              <input style={inputStyle} value={form.director} onChange={(e) => handleChange('director', e.target.value)} />
            </div>
          </div>
          <div style={fieldStyle}>
            <label style={styles.label}>Poster URL</label>
            <input style={inputStyle} value={form.posterUrl} onChange={(e) => handleChange('posterUrl', e.target.value)} placeholder="https://..." />
          </div>
          <div style={styles.modalActions}>
            <button type="button" style={{ ...styles.btn, ...styles.btnSecondary }} onClick={onClose}>Cancel</button>
            <button type="submit" style={{ ...styles.btn, ...styles.btnPrimary }} disabled={saving}>
              {saving ? 'Saving...' : (movie?.id ? 'Update' : 'Create')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default function Admin() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('Dashboard');
  const [stats, setStats] = useState({});
  const [movies, setMovies] = useState([]);
  const [theatres, setTheatres] = useState([]);
  const [screens, setScreens] = useState([]);
  const [shows, setShows] = useState([]);
  const [partners, setPartners] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showMovieModal, setShowMovieModal] = useState(false);
  const [editingMovie, setEditingMovie] = useState(null);
  const [showPartnerModal, setShowPartnerModal] = useState(false);
  const [partnerForm, setPartnerForm] = useState({ companyName: '', contactPerson: '', email: '', phone: '', password: '', commissionRate: '10' });

  const fetchDashboard = async () => {
    try {
      const res = await adminRequest('/admin/dashboard');
      setStats(res.data || res || {});
    } catch (err) {
      console.error('Failed to fetch dashboard stats:', err);
    }
  };

  const fetchMovies = async () => {
    try {
      const res = await adminRequest('/admin/movies');
      setMovies(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error('Failed to fetch movies:', err);
    }
  };

  const fetchTheatres = async () => {
    try {
      const res = await adminRequest('/admin/theatres');
      setTheatres(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error('Failed to fetch theatres:', err);
    }
  };

  const fetchScreens = async () => {
    try {
      const res = await adminRequest('/admin/screens');
      setScreens(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error('Failed to fetch screens:', err);
    }
  };

  const fetchShows = async () => {
    try {
      const res = await adminRequest('/admin/shows');
      setShows(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error('Failed to fetch shows:', err);
    }
  };

  const fetchPartners = async () => {
    try {
      const res = await adminRequest('/admin/partners');
      setPartners(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error('Failed to fetch partners:', err);
    }
  };

  const fetchBookings = async () => {
    try {
      const res = await adminRequest('/admin/bookings');
      setBookings(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error('Failed to fetch bookings:', err);
    }
  };

  const fetchAll = async () => {
    setLoading(true);
    setError('');
    try {
      await Promise.all([
        fetchDashboard(),
        fetchMovies(),
        fetchTheatres(),
        fetchScreens(),
        fetchShows(),
        fetchPartners(),
        fetchBookings(),
      ]);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    if (!localStorage.getItem('token') || (user.role && user.role !== 'ROLE_ADMIN')) {
      navigate('/login');
      return;
    }
    fetchAll();
  }, []);

  const handleDeleteMovie = async (id) => {
    if (!window.confirm('Delete this movie?')) return;
    try {
      await adminRequest(`/admin/movies/${id}`, { method: 'DELETE' });
      setMovies((prev) => prev.filter((m) => m.id !== id));
    } catch (err) {
      console.error('Failed to delete movie:', err);
      setError(err.message);
    }
  };

  const handleVerifyPartner = async (id) => {
    try {
      await adminRequest(`/admin/partners/${id}/verify`, { method: 'PUT' });
      setPartners((prev) => prev.map((p) => p.id === id ? { ...p, isVerified: true } : p));
    } catch (err) {
      console.error('Failed to verify partner:', err);
      setError(err.message);
    }
  };

  const handleCreatePartner = async () => {
    try {
      const res = await adminRequest('/admin/partners', {
        method: 'POST',
        body: JSON.stringify({
          ...partnerForm,
          commissionRate: parseFloat(partnerForm.commissionRate) || 10,
        }),
      });
      setPartners((prev) => [...prev, res.data]);
      setShowPartnerModal(false);
      setPartnerForm({ companyName: '', contactPerson: '', email: '', phone: '', password: '', commissionRate: '10' });
    } catch (err) {
      console.error('Failed to create partner:', err);
      setError(err.message);
    }
  };

  const handleSaveMovie = async () => {
    setShowMovieModal(false);
    setEditingMovie(null);
    await fetchMovies();
    await fetchDashboard();
  };

  const handleEditMovie = (movie) => {
    setEditingMovie(movie);
    setShowMovieModal(true);
  };

  const handleAddMovie = () => {
    setEditingMovie(null);
    setShowMovieModal(true);
  };

  const statCards = [
    { label: 'Movies', value: stats.totalMovies },
    { label: 'Theatres', value: stats.totalTheatres },
    { label: 'Screens', value: stats.totalScreens },
    { label: 'Shows', value: stats.totalShows },
    { label: 'Users', value: stats.totalUsers },
    { label: 'Partners', value: stats.totalPartners },
    { label: 'Bookings', value: stats.totalBookings },
  ];

  const movieColumns = [
    { key: 'title', label: 'Title' },
    { key: 'genre', label: 'Genre' },
    { key: 'durationMinutes', label: 'Duration', render: (r) => `${r.durationMinutes || 0} min` },
    { key: 'rating', label: 'Rating', render: (r) => r.rating > 0 ? `★ ${r.rating}` : '-' },
    { key: 'releaseDate', label: 'Release Date', render: (r) => r.releaseDate || '-' },
    {
      key: 'status',
      label: 'Status',
      render: (r) => (
        <span style={{ ...styles.badge, background: `${statusColor(r.status)}22`, color: statusColor(r.status) }}>
          {r.status || 'UNKNOWN'}
        </span>
      ),
    },
    {
      key: 'actions',
      label: 'Actions',
      render: (r) => (
        <div>
          <button
            style={{ ...styles.btn, ...styles.btnPrimary, ...styles.btnSmall }}
            onClick={() => handleEditMovie(r)}
          >
            Edit
          </button>
          <button
            style={{ ...styles.btn, ...styles.btnDanger, ...styles.btnSmall }}
            onClick={() => handleDeleteMovie(r.id)}
          >
            Delete
          </button>
        </div>
      ),
    },
  ];

  const theatreColumns = [
    { key: 'name', label: 'Name' },
    { key: 'city', label: 'City', render: (r) => r.city?.name || r.cityName || r.city || '-' },
    { key: 'address', label: 'Address' },
    { key: 'partner', label: 'Partner', render: (r) => r.partner?.companyName || r.partnerName || '-' },
    { key: 'screens', label: 'Screens', render: (r) => r.screenCount ?? (Array.isArray(r.screens) ? r.screens.length : '-') },
    { key: 'contactPhone', label: 'Contact', render: (r) => r.contactPhone || r.contact || '-' },
  ];

  const screenColumns = [
    { key: 'name', label: 'Screen', render: (r) => r.name || r.screenName || '-' },
    { key: 'theatre', label: 'Theatre', render: (r) => r.theatre?.name || r.theatreName || '-' },
    { key: 'type', label: 'Type', render: (r) => r.screenType || r.type || '-' },
    { key: 'totalSeats', label: 'Seats', render: (r) => r.totalSeats ?? '-' },
    { key: 'features', label: 'Features', render: (r) => Array.isArray(r.features) ? r.features.join(', ') : (r.features || '-') },
  ];

  const showColumns = [
    { key: 'movie', label: 'Movie', render: (r) => r.movieTitle || r.movie?.title || '-' },
    { key: 'theatre', label: 'Theatre', render: (r) => r.theatreName || r.theatre?.name || '-' },
    { key: 'screen', label: 'Screen', render: (r) => r.screenName || r.screen?.name || '-' },
    { key: 'showDate', label: 'Date', render: (r) => r.showDate || (r.showDateTime ? r.showDateTime.split('T')[0] : '-') },
    { key: 'showTime', label: 'Time', render: (r) => r.showTime || (r.showDateTime ? r.showDateTime.split('T')[1]?.substring(0, 5) : '-') },
    { key: 'language', label: 'Language' },
    { key: 'ticketPrice', label: 'Price', render: (r) => r.ticketPrice != null ? `Rs.${r.ticketPrice}` : '-' },
  ];

  const partnerColumns = [
    { key: 'companyName', label: 'Company', render: (r) => r.companyName || '-' },
    { key: 'contactPerson', label: 'Contact', render: (r) => r.contactPerson || '-' },
    { key: 'email', label: 'Email' },
    { key: 'phone', label: 'Phone' },
    {
      key: 'verified',
      label: 'Verified',
      render: (r) => (
        <span style={{ ...styles.badge, background: r.isVerified ? 'rgba(39,174,96,0.15)' : 'rgba(243,156,18,0.15)', color: r.isVerified ? '#27ae60' : '#f39c12' }}>
          {r.isVerified ? 'Yes' : 'No'}
        </span>
      ),
    },
    {
      key: 'active',
      label: 'Active',
      render: (r) => (
        <span style={{ ...styles.badge, background: r.isActive !== false ? 'rgba(39,174,96,0.15)' : 'rgba(231,76,60,0.15)', color: r.isActive !== false ? '#27ae60' : '#e74c3c' }}>
          {r.isActive !== false ? 'Yes' : 'No'}
        </span>
      ),
    },
    {
      key: 'actions',
      label: 'Actions',
      render: (r) => (
        !r.isVerified ? (
          <button
            style={{ ...styles.btn, ...styles.btnSuccess, ...styles.btnSmall }}
            onClick={() => handleVerifyPartner(r.id)}
          >
            Verify
          </button>
        ) : <span style={{ color: '#8899aa', fontSize: '12px' }}>Verified</span>
      ),
    },
  ];

  const bookingColumns = [
    { key: 'bookingReference', label: 'Reference' },
    { key: 'movie', label: 'Movie', render: (r) => r.movieTitle || r.movie?.title || '-' },
    { key: 'theatre', label: 'Theatre', render: (r) => r.theatreName || r.theatre?.name || '-' },
    { key: 'screen', label: 'Screen', render: (r) => r.screenName || r.screen?.name || '-' },
    { key: 'showDate', label: 'Date', render: (r) => r.showDate || (r.showDateTime ? r.showDateTime.split('T')[0] : '-') },
    { key: 'amount', label: 'Amount', render: (r) => r.finalAmount != null ? `Rs.${r.finalAmount}` : (r.totalAmount != null ? `Rs.${r.totalAmount}` : '-') },
    {
      key: 'status',
      label: 'Status',
      render: (r) => (
        <span style={{ ...styles.badge, background: `${statusColor(r.status)}22`, color: statusColor(r.status) }}>
          {r.status || 'UNKNOWN'}
        </span>
      ),
    },
    { key: 'createdAt', label: 'Booked At', render: (r) => r.createdAt || r.bookedAt || '-' },
  ];

  const renderTabContent = () => {
    if (loading) return <div style={styles.loading}>Loading...</div>;

    switch (activeTab) {
      case 'Dashboard':
        return (
          <div style={styles.statsGrid}>
            {statCards.map((s) => (
              <StatCard key={s.label} label={s.label} value={s.value} />
            ))}
          </div>
        );

      case 'Movies':
        return (
          <div style={styles.tableWrap}>
            <div style={styles.tableToolbar}>
              <h3 style={styles.tableTitle}>Movies ({movies.length})</h3>
              <button style={{ ...styles.btn, ...styles.btnPrimary }} onClick={handleAddMovie}>+ Add Movie</button>
            </div>
            <DataTable columns={movieColumns} rows={movies} emptyMessage="No movies found" />
          </div>
        );

      case 'Theatres':
        return (
          <div style={styles.tableWrap}>
            <div style={styles.tableToolbar}>
              <h3 style={styles.tableTitle}>Theatres ({theatres.length})</h3>
            </div>
            <DataTable columns={theatreColumns} rows={theatres} emptyMessage="No theatres found" />
          </div>
        );

      case 'Screens':
        return (
          <div style={styles.tableWrap}>
            <div style={styles.tableToolbar}>
              <h3 style={styles.tableTitle}>Screens ({screens.length})</h3>
            </div>
            <DataTable columns={screenColumns} rows={screens} emptyMessage="No screens found" />
          </div>
        );

      case 'Shows':
        return (
          <div style={styles.tableWrap}>
            <div style={styles.tableToolbar}>
              <h3 style={styles.tableTitle}>Shows ({shows.length})</h3>
            </div>
            <DataTable columns={showColumns} rows={shows} emptyMessage="No shows found" />
          </div>
        );

      case 'Partners':
        return (
          <div style={styles.tableWrap}>
            <div style={styles.tableToolbar}>
              <h3 style={styles.tableTitle}>Partners ({partners.length})</h3>
              <button style={{ ...styles.btn, ...styles.btnPrimary }} onClick={() => setShowPartnerModal(true)}>+ Add Partner</button>
            </div>
            <DataTable columns={partnerColumns} rows={partners} emptyMessage="No partners found" />
            {showPartnerModal && (
              <div style={styles.modalOverlay} onClick={() => setShowPartnerModal(false)}>
                <div style={styles.modal} onClick={(e) => e.stopPropagation()}>
                  <h3 style={styles.modalTitle}>Add Theatre Partner</h3>
                  <div style={styles.formGroup}>
                    <label style={styles.label}>Company Name</label>
                    <input style={styles.input} value={partnerForm.companyName} onChange={(e) => setPartnerForm({ ...partnerForm, companyName: e.target.value })} />
                  </div>
                  <div style={styles.formGroup}>
                    <label style={styles.label}>Contact Person</label>
                    <input style={styles.input} value={partnerForm.contactPerson} onChange={(e) => setPartnerForm({ ...partnerForm, contactPerson: e.target.value })} />
                  </div>
                  <div style={styles.formGroup}>
                    <label style={styles.label}>Email</label>
                    <input style={styles.input} type="email" value={partnerForm.email} onChange={(e) => setPartnerForm({ ...partnerForm, email: e.target.value })} />
                  </div>
                  <div style={styles.formGroup}>
                    <label style={styles.label}>Phone</label>
                    <input style={styles.input} value={partnerForm.phone} onChange={(e) => setPartnerForm({ ...partnerForm, phone: e.target.value })} />
                  </div>
                  <div style={styles.formGroup}>
                    <label style={styles.label}>Password</label>
                    <input style={styles.input} type="password" value={partnerForm.password} onChange={(e) => setPartnerForm({ ...partnerForm, password: e.target.value })} />
                  </div>
                  <div style={styles.formGroup}>
                    <label style={styles.label}>Commission Rate (%)</label>
                    <input style={styles.input} type="number" value={partnerForm.commissionRate} onChange={(e) => setPartnerForm({ ...partnerForm, commissionRate: e.target.value })} />
                  </div>
                  <div style={styles.modalActions}>
                    <button style={{ ...styles.btn, ...styles.btnSecondary }} onClick={() => setShowPartnerModal(false)}>Cancel</button>
                    <button style={{ ...styles.btn, ...styles.btnPrimary }} onClick={handleCreatePartner}>Create Partner</button>
                  </div>
                </div>
              </div>
            )}
          </div>
        );

      case 'Bookings':
        return (
          <div style={styles.tableWrap}>
            <div style={styles.tableToolbar}>
              <h3 style={styles.tableTitle}>Bookings ({bookings.length})</h3>
            </div>
            <DataTable columns={bookingColumns} rows={bookings} emptyMessage="No bookings found" />
          </div>
        );

      default:
        return null;
    }
  };

  return (
    <div style={styles.page}>
      <div style={styles.header}>
        <h1 style={styles.headerTitle}>Admin Dashboard</h1>
        <Link to="/" style={styles.backLink}>&larr; Back to Home</Link>
      </div>

      {error && <div style={styles.error}>{error}</div>}

      <div style={styles.tabs}>
        {TABS.map((tab) => (
          <button
            key={tab}
            style={activeTab === tab ? styles.tabActive : styles.tab}
            onClick={() => setActiveTab(tab)}
            onMouseEnter={(e) => {
              if (activeTab !== tab) e.target.style.color = '#ccd6e0';
            }}
            onMouseLeave={(e) => {
              if (activeTab !== tab) e.target.style.color = '#8899aa';
            }}
          >
            {tab}
          </button>
        ))}
      </div>

      {renderTabContent()}

      {showMovieModal && (
        <MovieFormModal
          movie={editingMovie}
          onClose={() => { setShowMovieModal(false); setEditingMovie(null); }}
          onSave={handleSaveMovie}
        />
      )}
    </div>
  );
}
