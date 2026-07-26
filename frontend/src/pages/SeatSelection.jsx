import { useState, useEffect, useCallback, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { useAuth } from '../context/AuthContext';

export default function SeatSelection() {
  const { showId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [show, setShow] = useState(null);
  const [selected, setSelected] = useState([]);
  const [loading, setLoading] = useState(true);
  const [booking, setBooking] = useState(false);
  const [error, setError] = useState('');
  const [lockId, setLockId] = useState(null);
  const [lockTimer, setLockTimer] = useState(0);
  const [lockedSeats, setLockedSeats] = useState([]);
  const timerRef = useRef(null);

  useEffect(() => {
    api.getShow(showId)
      .then((res) => setShow(res.data))
      .finally(() => setLoading(false));
  }, [showId]);

  const fetchLockedSeats = useCallback(async () => {
    try {
      const res = await api.getLockedSeats(showId);
      if (res.data && res.data.lockedSeats) {
        setLockedSeats(res.data.lockedSeats);
      }
    } catch (e) {
      // ignore
    }
  }, [showId]);

  useEffect(() => {
    fetchLockedSeats();
    const interval = setInterval(fetchLockedSeats, 10000);
    return () => clearInterval(interval);
  }, [fetchLockedSeats]);

  useEffect(() => {
    if (lockTimer > 0) {
      timerRef.current = setTimeout(() => setLockTimer(lockTimer - 1), 1000);
      return () => clearTimeout(timerRef.current);
    } else if (lockId) {
      setLockId(null);
      setSelected([]);
      setError('Lock expired. Please select seats again.');
      fetchLockedSeats();
    }
  }, [lockTimer, lockId, fetchLockedSeats]);

  if (loading) return <div className="container"><p>Loading seats...</p></div>;
  if (!show) return <div className="container"><p>Show not found.</p></div>;

  const seats = show.seats || [];
  const rows = {};
  seats.forEach((s) => {
    if (!rows[s.rowLabel]) rows[s.rowLabel] = [];
    rows[s.rowLabel].push(s);
  });
  Object.values(rows).forEach((row) => row.sort((a, b) => a.seatNumber - b.seatNumber));

  const isSeatLockedByOther = (seatId) => {
    return lockedSeats.includes(seatId) && !selected.find((s) => s.id === seatId);
  };

  const toggleSeat = (seat) => {
    if (!seat.isAvailable || isSeatLockedByOther(seat.id)) return;
    setError('');
    setSelected((prev) =>
      prev.find((s) => s.id === seat.id)
        ? prev.filter((s) => s.id !== seat.id)
        : prev.length < 10 ? [...prev, seat] : prev
    );
  };

  const total = selected.reduce((sum, s) => sum + parseFloat(s.price || 0), 0);
  const convenienceFee = (total * 0.025).toFixed(2);
  const grandTotal = (total + parseFloat(convenienceFee)).toFixed(2);

  const formatTimer = (seconds) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  };

  const handleLockSeats = async () => {
    if (!user) {
      navigate('/login');
      return;
    }
    if (selected.length === 0) return;
    setBooking(true);
    setError('');
    try {
      const res = await api.lockSeats({
        showId: show.id,
        seatIds: selected.map((s) => s.id),
      });
      if (res.data && res.data.locked) {
        setLockId(res.data.lockId);
        setLockTimer(300);
      } else {
        setError(res.message || 'Failed to lock seats');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBooking(false);
    }
  };

  const handleConfirmBooking = async () => {
    if (!lockId) return;
    setBooking(true);
    setError('');
    try {
      const res = await api.createBooking({
        showId: show.id,
        seatIds: selected.map((s) => s.id),
        lockId: lockId,
        paymentMethod: 'CARD',
      });
      const bookingData = res.data;
      await api.confirmBooking(bookingData.id, 'mock-payment-' + Date.now());
      clearTimeout(timerRef.current);
      navigate('/bookings');
    } catch (err) {
      setError(err.message);
    } finally {
      setBooking(false);
    }
  };

  const handleReleaseAndReselect = async () => {
    if (lockId) {
      try {
        await api.releaseSeats({
          lockId: lockId,
          showId: show.id,
          seatIds: selected.map((s) => s.id),
        });
      } catch (e) {
        // ignore
      }
    }
    setLockId(null);
    setLockTimer(0);
    setSelected([]);
    clearTimeout(timerRef.current);
    fetchLockedSeats();
  };

  const typeColors = {
    VIP: '#e74c3c',
    PREMIUM: '#f39c12',
    REGULAR: '#3498db',
    STANDARD: '#3498db',
    RECLINER: '#9b59b6',
  };

  return (
    <div className="container">
      <button onClick={() => navigate(-1)} className="back-btn">&larr; Back</button>
      <h2>{show.movieTitle}</h2>
      <p className="meta">{show.theatreName} &middot; {show.screenName} &middot; {show.showDate} {show.showTime?.slice(0, 5)}</p>

      {lockId && (
        <div className="lock-timer-banner">
          <span className="lock-icon">🔒</span>
          <span>Seats locked for <strong>{formatTimer(lockTimer)}</strong></span>
          <span className="lock-seats">{selected.map((s) => `${s.rowLabel}${s.seatNumber}`).join(', ')}</span>
        </div>
      )}

      <div className="screen-indicator">SCREEN</div>

      <div className="seat-map">
        {Object.entries(rows).map(([label, rowSeats]) => (
          <div key={label} className="seat-row">
            <span className="row-label">{label}</span>
            {rowSeats.map((seat) => (
              <button
                key={seat.id}
                className={`seat ${!seat.isAvailable ? 'taken' : ''} ${isSeatLockedByOther(seat.id) ? 'locked' : ''} ${selected.find((s) => s.id === seat.id) ? 'selected' : ''}`}
                style={{ borderColor: typeColors[seat.seatType] || '#555' }}
                onClick={() => toggleSeat(seat)}
                disabled={!seat.isAvailable || isSeatLockedByOther(seat.id)}
                title={`${seat.seatType} - Rs.${seat.price}${isSeatLockedByOther(seat.id) ? ' (Locked by another user)' : ''}`}
              >
                {seat.seatNumber}
              </button>
            ))}
            <span className="row-label">{label}</span>
          </div>
        ))}
      </div>

      <div className="legend">
        {Object.entries(typeColors).map(([type, color]) => (
          <span key={type} className="legend-item">
            <span className="seat legend-seat" style={{ borderColor: color }}>{type[0]}</span> {type}
          </span>
        ))}
        <span className="legend-item"><span className="seat legend-seat taken">X</span> Taken</span>
        <span className="legend-item"><span className="seat legend-seat locked">L</span> Locked</span>
        <span className="legend-item"><span className="seat legend-seat selected">&#10003;</span> Selected</span>
      </div>

      {selected.length > 0 && (
        <div className="booking-summary">
          {error && <p className="error">{error}</p>}
          <p>Selected: {selected.map((s) => `${s.rowLabel}${s.seatNumber}`).join(', ')}</p>
          <div className="price-breakdown">
            <div className="price-row"><span>Seats ({selected.length})</span><span>Rs.{total.toFixed(2)}</span></div>
            <div className="price-row"><span>Convenience Fee (2.5%)</span><span>Rs.{convenienceFee}</span></div>
            <div className="price-row total"><span>Total</span><span>Rs.{grandTotal}</span></div>
          </div>

          {!lockId ? (
            <button className="btn btn-primary" onClick={handleLockSeats} disabled={booking}>
              {booking ? 'Locking Seats...' : `Lock ${selected.length} Seat(s)`}
            </button>
          ) : (
            <div className="lock-actions">
              <button className="btn btn-success" onClick={handleConfirmBooking} disabled={booking}>
                {booking ? 'Confirming...' : 'Confirm & Pay'}
              </button>
              <button className="btn btn-secondary" onClick={handleReleaseAndReselect}>
                Change Seats
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
