import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Register() {
  const [form, setForm] = useState({ email: '', phone: '', password: '', firstName: '', lastName: '', city: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await register(form);
      navigate('/');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container auth-page">
      <div className="auth-card">
        <h1>Sign Up</h1>
        {error && <p className="error">{error}</p>}
        <form onSubmit={handleSubmit}>
          <input type="text" placeholder="First Name" value={form.firstName} onChange={update('firstName')} required />
          <input type="text" placeholder="Last Name" value={form.lastName} onChange={update('lastName')} />
          <input type="email" placeholder="Email" value={form.email} onChange={update('email')} required />
          <input type="tel" placeholder="Phone" value={form.phone} onChange={update('phone')} required />
          <input type="text" placeholder="City" value={form.city} onChange={update('city')} />
          <input type="password" placeholder="Password" value={form.password} onChange={update('password')} required />
          <button type="submit" className="btn btn-primary full" disabled={loading}>
            {loading ? 'Creating account...' : 'Sign Up'}
          </button>
        </form>
        <p className="alt">Already have an account? <Link to="/login">Login</Link></p>
      </div>
    </div>
  );
}
