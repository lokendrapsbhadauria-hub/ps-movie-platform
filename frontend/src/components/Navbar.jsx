import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className="navbar">
      <Link to="/" className="logo">PS Movies</Link>
      <div className="nav-links">
        {user ? (
          <>
            {user.role === 'ROLE_ADMIN' && (
              <Link to="/admin" className="btn btn-sm" style={{ marginRight: '0.5rem' }}>Admin Panel</Link>
            )}
            {user.role === 'ROLE_PARTNER' && (
              <Link to="/partner" className="btn btn-sm" style={{ marginRight: '0.5rem' }}>Partner Dashboard</Link>
            )}
            {(!user.role || user.role === 'ROLE_USER') && (
              <Link to="/bookings" style={{ marginRight: '0.5rem' }}>My Bookings</Link>
            )}
            <span className="user-name">{user.firstName || user.email}</span>
            <button onClick={handleLogout} className="btn btn-sm">Logout</button>
          </>
        ) : (
          <>
            <Link to="/login" className="btn btn-sm">Login</Link>
            <Link to="/register" className="btn btn-primary btn-sm">Sign Up</Link>
          </>
        )}
      </div>
    </nav>
  );
}
