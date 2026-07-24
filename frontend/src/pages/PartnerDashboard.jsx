import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

const BASE = '/api/v1';

async function partnerRequest(path, options = {}) {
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

const tabs = ['Dashboard', 'My Theatres', 'My Screens', 'My Shows', 'My Bookings'];

const styles = {
  container: { minHeight: '100vh', backgroundColor: '#1a1a2e', color: '#fff', padding: '20px', fontFamily: "'Segoe UI', Tahoma, Geneva, Verdana, sans-serif" },
  header: { textAlign: 'center', marginBottom: '30px' },
  headerTitle: { fontSize: '28px', fontWeight: '700', marginBottom: '5px', color: '#e94560' },
  headerSubtitle: { fontSize: '14px', color: '#aaa' },
  tabContainer: { display: 'flex', justifyContent: 'center', gap: '10px', marginBottom: '30px', flexWrap: 'wrap' },
  tab: (active) => ({
    padding: '10px 24px', borderRadius: '8px',
    border: active ? '2px solid #e94560' : '2px solid #333',
    backgroundColor: active ? '#e94560' : 'transparent',
    color: active ? '#fff' : '#ccc', cursor: 'pointer', fontSize: '14px', fontWeight: '600', transition: 'all 0.2s',
  }),
  statsGrid: { display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '20px', marginBottom: '30px' },
  statCard: { backgroundColor: '#16213e', borderRadius: '12px', padding: '24px', textAlign: 'center', border: '1px solid #1f3056' },
  statValue: { fontSize: '32px', fontWeight: '700', color: '#e94560', marginBottom: '8px' },
  statLabel: { fontSize: '13px', color: '#aaa', textTransform: 'uppercase', letterSpacing: '1px' },
  tableContainer: { backgroundColor: '#16213e', borderRadius: '12px', overflow: 'hidden', border: '1px solid #1f3056' },
  table: { width: '100%', borderCollapse: 'collapse' },
  th: { backgroundColor: '#0f3460', color: '#e94560', padding: '14px 16px', textAlign: 'left', fontSize: '13px', fontWeight: '600', textTransform: 'uppercase', letterSpacing: '0.5px', borderBottom: '2px solid #e94560' },
  td: { padding: '12px 16px', fontSize: '14px', borderBottom: '1px solid #1f3056', color: '#ddd' },
  badge: (type) => {
    const colors = { success: { bg: '#1b4332', color: '#40c057' }, warning: { bg: '#7c4a03', color: '#fcc419' }, danger: { bg: '#5c1a1a', color: '#e94560' }, info: { bg: '#0c3547', color: '#15aabf' }, primary: { bg: '#1a2a5e', color: '#4dabf7' } };
    const c = colors[type] || colors.info;
    return { padding: '4px 12px', borderRadius: '20px', fontSize: '12px', fontWeight: '600', backgroundColor: c.bg, color: c.color, display: 'inline-block' };
  },
  loading: { textAlign: 'center', padding: '60px', color: '#aaa', fontSize: '16px' },
  error: { textAlign: 'center', padding: '30px', color: '#e94560', fontSize: '14px', backgroundColor: '#16213e', borderRadius: '12px', marginBottom: '20px' },
  empty: { textAlign: 'center', padding: '50px 20px', color: '#888', fontSize: '15px' },
};

function StatCard({ value, label }) {
  return (
    <div style={styles.statCard} onMouseEnter={(e) => { e.currentTarget.style.transform = 'translateY(-4px)'; }} onMouseLeave={(e) => { e.currentTarget.style.transform = 'translateY(0)'; }}>
      <div style={styles.statValue}>{value}</div>
      <div style={styles.statLabel}>{label}</div>
    </div>
  );
}

function StatusBadge({ status }) {
  const val = (status || '').toLowerCase();
  let type = 'info';
  if (val === 'confirmed' || val === 'success' || val === 'active') type = 'success';
  else if (val === 'pending' || val === 'processing') type = 'warning';
  else if (val === 'cancelled' || val === 'failed') type = 'danger';
  return <span style={styles.badge(type)}>{status || 'N/A'}</span>;
}

function DataTable({ columns, data, renderCell }) {
  return (
    <div style={styles.tableContainer}>
      <table style={styles.table}>
        <thead>
          <tr>{columns.map((col) => <th key={col} style={styles.th}>{col}</th>)}</tr>
        </thead>
        <tbody>
          {data.map((row, i) => (
            <tr key={row.id || i} style={{ backgroundColor: i % 2 === 0 ? 'transparent' : 'rgba(255,255,255,0.02)' }}
              onMouseEnter={(e) => { e.currentTarget.style.backgroundColor = 'rgba(233,69,96,0.08)'; }}
              onMouseLeave={(e) => { e.currentTarget.style.backgroundColor = i % 2 === 0 ? 'transparent' : 'rgba(255,255,255,0.02)'; }}>
              {renderCell(row, i)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default function PartnerDashboard() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('Dashboard');
  const [stats, setStats] = useState(null);
  const [theatres, setTheatres] = useState([]);
  const [screens, setScreens] = useState([]);
  const [shows, setShows] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    if (!localStorage.getItem('token') || (user.role && user.role !== 'ROLE_PARTNER')) {
      navigate('/login');
      return;
    }
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await partnerRequest('/partner/dashboard');
      if (res.success) setStats(res.data);
      else setError(res.message || 'Failed to load dashboard');
    } catch (err) {
      console.error('Dashboard error:', err);
      setError('Failed to load dashboard.');
    } finally {
      setLoading(false);
    }
  };

  const fetchTheatres = async () => {
    try {
      const res = await partnerRequest('/partner/theatres');
      if (res.success) setTheatres(res.data || []);
    } catch (err) { console.error(err); }
  };

  const fetchScreens = async () => {
    try {
      const res = await partnerRequest('/partner/screens');
      if (res.success) setScreens(res.data || []);
    } catch (err) { console.error(err); }
  };

  const fetchShows = async () => {
    try {
      const res = await partnerRequest('/partner/shows');
      if (res.success) setShows(res.data || []);
    } catch (err) { console.error(err); }
  };

  const fetchBookings = async () => {
    try {
      const res = await partnerRequest('/partner/bookings');
      if (res.success) setBookings(res.data || []);
    } catch (err) { console.error(err); }
  };

  const handleTabChange = (tab) => {
    setActiveTab(tab);
    if (tab === 'My Theatres' && theatres.length === 0) fetchTheatres();
    if (tab === 'My Screens' && screens.length === 0) fetchScreens();
    if (tab === 'My Shows' && shows.length === 0) fetchShows();
    if (tab === 'My Bookings' && bookings.length === 0) fetchBookings();
  };

  const formatCurrency = (a) => `₹${Number(a || 0).toLocaleString('en-IN')}`;
  const formatDate = (d) => { if (!d) return 'N/A'; try { return new Date(d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }); } catch { return d; } };
  const formatDateTime = (d) => { if (!d) return 'N/A'; try { return new Date(d).toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }); } catch { return d; } };

  const renderDashboard = () => (
    <div style={styles.statsGrid}>
      <StatCard value={stats?.totalTheatres ?? 0} label="Theatres" />
      <StatCard value={stats?.totalScreens ?? 0} label="Screens" />
      <StatCard value={stats?.totalShows ?? 0} label="Shows" />
      <StatCard value={stats?.totalBookings ?? 0} label="Bookings" />
      <StatCard value={formatCurrency(stats?.totalRevenue)} label="Total Revenue" />
      <StatCard value={stats?.todayBookings ?? 0} label="Today's Bookings" />
      <StatCard value={formatCurrency(stats?.todayRevenue)} label="Today's Revenue" />
    </div>
  );

  const renderContent = () => {
    if (loading) return <div style={styles.loading}>Loading dashboard...</div>;
    if (error) return <div style={styles.error}>{error}</div>;

    if (activeTab === 'Dashboard') return renderDashboard();

    if (activeTab === 'My Theatres') {
      if (theatres.length === 0) return <div style={styles.empty}>No theatres found.</div>;
      return <DataTable columns={['Name', 'City', 'Address', 'Contact', 'Screens']} data={theatres}
        renderCell={(t) => (<>
          <td style={styles.td}>{t.name}</td>
          <td style={styles.td}>{t.cityName || t.city || 'N/A'}</td>
          <td style={styles.td}>{t.address}</td>
          <td style={styles.td}>{t.contactPhone || 'N/A'}</td>
          <td style={styles.td}>{t.totalScreens ?? 'N/A'}</td>
        </>)} />;
    }

    if (activeTab === 'My Screens') {
      if (screens.length === 0) return <div style={styles.empty}>No screens found.</div>;
      return <DataTable columns={['Screen', 'Theatre', 'Type', 'Seats', 'Dolby', 'IMAX', '3D']} data={screens}
        renderCell={(s) => (<>
          <td style={styles.td}>{s.name}</td>
          <td style={styles.td}>{s.theatreName || 'N/A'}</td>
          <td style={styles.td}>{s.screenType || 'Standard'}</td>
          <td style={styles.td}>{s.totalSeats ?? 'N/A'}</td>
          <td style={styles.td}>{s.hasDolbyAtmos ? '✅' : '—'}</td>
          <td style={styles.td}>{s.hasImax ? '✅' : '—'}</td>
          <td style={styles.td}>{s.has3d ? '✅' : '—'}</td>
        </>)} />;
    }

    if (activeTab === 'My Shows') {
      if (shows.length === 0) return <div style={styles.empty}>No shows found.</div>;
      return <DataTable columns={['Movie', 'Theatre', 'Screen', 'Date', 'Time', 'Language', 'Price']} data={shows}
        renderCell={(s) => (<>
          <td style={styles.td}>{s.movieTitle || 'N/A'}</td>
          <td style={styles.td}>{s.theatreName || 'N/A'}</td>
          <td style={styles.td}>{s.screenName || 'N/A'}</td>
          <td style={styles.td}>{formatDate(s.showDate)}</td>
          <td style={styles.td}>{s.showTime || 'N/A'}</td>
          <td style={styles.td}>{s.language || 'N/A'}</td>
          <td style={styles.td}>{formatCurrency(s.basePrice)}</td>
        </>)} />;
    }

    if (activeTab === 'My Bookings') {
      if (bookings.length === 0) return <div style={styles.empty}>No bookings found.</div>;
      return <DataTable columns={['Reference', 'Movie', 'Theatre', 'Screen', 'Date/Time', 'Amount', 'Status', 'Booked At']} data={bookings}
        renderCell={(b) => (<>
          <td style={{ ...styles.td, fontFamily: 'monospace', color: '#e94560' }}>{b.bookingReference || 'N/A'}</td>
          <td style={styles.td}>{b.movieTitle || 'N/A'}</td>
          <td style={styles.td}>{b.theatreName || 'N/A'}</td>
          <td style={styles.td}>{b.screenName || 'N/A'}</td>
          <td style={styles.td}>{formatDateTime(b.showDateTime)}</td>
          <td style={styles.td}>{formatCurrency(b.finalAmount)}</td>
          <td style={styles.td}><StatusBadge status={b.status} /></td>
          <td style={styles.td}>{formatDateTime(b.bookedAt)}</td>
        </>)} />;
    }

    return null;
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.headerTitle}>Partner Dashboard</h1>
        <p style={styles.headerSubtitle}>Manage your theatres, screens, shows & bookings</p>
      </div>
      <div style={styles.tabContainer}>
        {tabs.map((tab) => (
          <button key={tab} style={styles.tab(activeTab === tab)} onClick={() => handleTabChange(tab)}>{tab}</button>
        ))}
      </div>
      {renderContent()}
    </div>
  );
}
