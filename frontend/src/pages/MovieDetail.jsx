import { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { api } from '../api';

export default function MovieDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [movie, setMovie] = useState(null);
  const [shows, setShows] = useState([]);
  const [selectedDate, setSelectedDate] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.getMovie(id)
      .then((res) => setMovie(res.data))
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => {
    if (!movie) return;
    const today = new Date().toISOString().slice(0, 10);
    setSelectedDate(today);
    api.getShows(movie.id, 'c0000000-0000-0000-0000-000000000001', today)
      .then((res) => setShows(Array.isArray(res.data) ? res.data : []))
      .catch(() => setShows([]));
  }, [movie]);

  if (loading) return <div className="container"><p>Loading...</p></div>;
  if (!movie) return <div className="container"><p>Movie not found.</p></div>;

  const dates = [];
  for (let i = 0; i < 7; i++) {
    const d = new Date();
    d.setDate(d.getDate() + i);
    dates.push(d.toISOString().slice(0, 10));
  }

  const handleDateChange = (date) => {
    setSelectedDate(date);
    api.getShows(movie.id, 'c0000000-0000-0000-0000-000000000001', date)
      .then((res) => setShows(Array.isArray(res.data) ? res.data : []))
      .catch(() => setShows([]));
  };

  return (
    <div className="container">
      <button onClick={() => navigate(-1)} className="back-btn">&larr; Back</button>
      <div className="movie-detail">
        <div className="detail-poster">
          {movie.posterUrl ? <img src={movie.posterUrl} alt={movie.title} /> : <div className="poster-placeholder large">{movie.title[0]}</div>}
        </div>
        <div className="detail-info">
          <h1>{movie.title}</h1>
          <p className="meta">{movie.genre} &middot; {movie.durationMinutes} min &middot; {(movie.languages || []).join(', ')}</p>
          {movie.rating > 0 && <p className="rating">&#9733; {movie.rating}/5</p>}
          {movie.director && <p><strong>Director:</strong> {movie.director}</p>}
          {movie.castMembers?.length > 0 && <p><strong>Cast:</strong> {movie.castMembers.join(', ')}</p>}
          {movie.description && <p className="desc">{movie.description}</p>}
        </div>
      </div>

      <h2>Select Date</h2>
      <div className="date-picker">
        {dates.map((d) => (
          <button
            key={d}
            className={`date-btn ${selectedDate === d ? 'active' : ''}`}
            onClick={() => handleDateChange(d)}
          >
            {new Date(d + 'T00:00:00').toLocaleDateString('en-US', { weekday: 'short', day: 'numeric', month: 'short' })}
          </button>
        ))}
      </div>

      <h2>Showtimes</h2>
      {shows.length === 0 ? (
        <p className="empty">No shows available for this date.</p>
      ) : (
        <div className="shows-list">
          {shows.map((s) => (
            <div key={s.id} className="show-card">
              <div className="show-info">
                <h3>{s.theatreName}</h3>
                <p className="meta">{s.screenName} &middot; {s.language}</p>
                <p className="show-time">{s.showTime?.slice(0, 5)}</p>
                <p className="price">&#8377;{s.basePrice}</p>
                <p className="seats">{s.availableSeats} seats available</p>
              </div>
              <Link to={`/shows/${s.id}/seats`} className="btn btn-primary">Book</Link>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
