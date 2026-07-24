import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import { useAuth } from '../context/AuthContext';

export default function Bookings() {
  const { user } = useAuth();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) return;
    api.getUserBookings()
      .then((res) => setBookings(Array.isArray(res.data) ? res.data : []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [user]);

  const handleCancel = async (id) => {
    if (!confirm('Cancel this booking?')) return;
    setError('');
    try {
      await api.cancelBooking(id);
      setBookings((prev) => prev.map((b) => b.id === id ? { ...b, status: 'CANCELLED' } : b));
    } catch (err) {
      setError(err.message);
    }
  };

  if (!user) return <div className="container"><p>Please <Link to="/login">login</Link> to view bookings.</p></div>;
  if (loading) return <div className="container"><p>Loading bookings...</p></div>;

  const statusColors = {
    CONFIRMED: '#27ae60',
    PENDING: '#f39c12',
    CANCELLED: '#e74c3c',
    EXPIRED: '#95a5a6',
  };

  return (
    <div className="container">
      <h1>My Bookings</h1>
      {error && <p className="error">{error}</p>}
      {bookings.length === 0 ? (
        <div className="empty">
          <p>No bookings yet.</p>
          <Link to="/" className="btn btn-primary">Browse Movies</Link>
        </div>
      ) : (
        <div className="bookings-list">
          {bookings.map((b) => (
            <div key={b.id} className="booking-card">
              <div className="booking-header">
                <h3>{b.movieTitle}</h3>
                <span className="status" style={{ color: statusColors[b.status] || '#333' }}>{b.status}</span>
              </div>
              <div className="booking-details">
                <p>{b.theatreName} &middot; {b.screenName}</p>
                <p>{b.showDateTime?.replace('T', ' ')} &middot; {b.language}</p>
                <p>Seats: {(b.seats || []).map((s) => `${s.rowLabel}${s.seatNumber}`).join(', ')}</p>
                <p>Ref: {b.bookingReference}</p>
                <p className="total">Total: Rs.{b.finalAmount}</p>
              </div>
              {b.status === 'CONFIRMED' && (
                <button className="btn" onClick={() => handleCancel(b.id)}>Cancel</button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
