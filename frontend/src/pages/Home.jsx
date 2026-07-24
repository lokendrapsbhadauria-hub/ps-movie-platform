import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function Home() {
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.getActiveMovies()
      .then((res) => setMovies(Array.isArray(res.data) ? res.data : []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="container"><p>Loading movies...</p></div>;

  return (
    <div className="container">
      <h1>Now Showing</h1>
      {movies.length === 0 ? (
        <p className="empty">No movies available yet.</p>
      ) : (
        <div className="movie-grid">
          {movies.map((m) => (
            <Link to={`/movies/${m.id}`} key={m.id} className="movie-card">
              <div className="poster">
                {m.posterUrl ? (
                  <img src={m.posterUrl} alt={m.title} />
                ) : (
                  <div className="poster-placeholder">{m.title[0]}</div>
                )}
              </div>
              <div className="info">
                <h3>{m.title}</h3>
                <p className="meta">{m.genre} &middot; {m.durationMinutes} min</p>
                {m.rating > 0 && <span className="rating">&#9733; {m.rating}</span>}
                <p className="languages">{(m.languages || []).join(', ')}</p>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
