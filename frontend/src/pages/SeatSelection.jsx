import { useState, useEffect } from 'react';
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

  useEffect(() => {
    api.getShow(showId)
      .then((res) => setShow(res.data))
      .finally(() => setLoading(false));
  }, [showId]);

  if (loading) return <div className="container"><p>Loading seats...</p></div>;
  if (!show) return <div className="container"><p>Show not found.</p></div>;

  const seats = show.seats || [];
  const rows = {};
  seats.forEach((s) => {
    if (!rows[s.rowLabel]) rows[s.rowLabel] = [];
    rows[s.rowLabel].push(s);
  });
  Object.values(rows).forEach((row) => row.sort((a, b) => a.seatNumber - b.seatNumber));

  const toggleSeat = (seat) => {
    if (!seat.isAvailable) return;
    setSelected((prev) =>
      prev.find((s) => s.id === seat.id)
        ? prev.filter((s) => s.id !== seat.id)
        : prev.length < 10 ? [...prev, seat] : prev
    );
  };

  const total = selected.reduce((sum, s) => sum + parseFloat(s.price || 0), 0);

  const handleBooking = async () => {
    if (!user) {
      navigate('/login');
      return;
    }
    setBooking(true);
    setError('');
    try {
      const res = await api.createBooking({
        showId: show.id,
        seatIds: selected.map((s) => s.id),
        paymentMethod: 'CARD',
      });
      const bookingData = res.data;
      await api.confirmBooking(bookingData.id, 'mock-payment-' + Date.now());
      navigate('/bookings');
    } catch (err) {
      setError(err.message);
    } finally {
      setBooking(false);
    }
  };

  const typeColors = {
    VIP: '#e74c3c',
    PREMIUM: '#f39c12',
    STANDARD: '#3498db',
  };

  return (
    <div className="container">
      <button onClick={() => navigate(-1)} className="back-btn">&larr; Back</button>
      <h2>{show.movieTitle}</h2>
      <p className="meta">{show.theatreName} &middot; {show.screenName} &middot; {show.showDate} {show.showTime?.slice(0, 5)}</p>

      <div className="screen-indicator">SCREEN</div>

      <div className="seat-map">
        {Object.entries(rows).map(([label, rowSeats]) => (
          <div key={label} className="seat-row">
            <span className="row-label">{label}</span>
            {rowSeats.map((seat) => (
              <button
                key={seat.id}
                className={`seat ${!seat.isAvailable ? 'taken' : ''} ${selected.find((s) => s.id === seat.id) ? 'selected' : ''}`}
                style={{ borderColor: typeColors[seat.seatType] || '#555' }}
                onClick={() => toggleSeat(seat)}
                disabled={!seat.isAvailable}
                title={`${seat.seatType} - Rs.${seat.price}`}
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
        <span className="legend-item"><span className="seat legend-seat selected">&#10003;</span> Selected</span>
      </div>

      {selected.length > 0 && (
        <div className="booking-summary">
          {error && <p className="error">{error}</p>}
          <p>Selected: {selected.map((s) => `${s.rowLabel}${s.seatNumber}`).join(', ')}</p>
          <p className="total">Total: Rs.{total.toFixed(2)}</p>
          <button className="btn btn-primary" onClick={handleBooking} disabled={booking}>
            {booking ? 'Booking...' : `Book ${selected.length} seat(s)`}
          </button>
        </div>
      )}
    </div>
  );
}
