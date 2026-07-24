import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const demoAccounts = {
  admin: { email: 'admin@psmovies.com', password: 'admin123' },
  partner: { email: 'partner@psmovies.com', password: 'partner123' },
};

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loginType, setLoginType] = useState('customer');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login, loginPartner } = useAuth();
  const navigate = useNavigate();

  const fillDemo = (type) => {
    const demo = demoAccounts[type];
    setEmail(demo.email);
    setPassword(demo.password);
    if (type === 'partner') setLoginType('partner');
    else setLoginType('customer');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      if (loginType === 'partner') {
        await loginPartner(email, password);
        navigate('/partner');
      } else {
        await login(email, password);
        navigate('/');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container auth-page">
      <div className="auth-card">
        <h1>Login</h1>
        {error && <p className="error">{error}</p>}
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
          <button type="button" onClick={() => setLoginType('customer')} className={`btn ${loginType === 'customer' ? 'btn-primary' : ''}`} style={{ flex: 1 }}>Customer</button>
          <button type="button" onClick={() => setLoginType('partner')} className={`btn ${loginType === 'partner' ? 'btn-primary' : ''}`} style={{ flex: 1 }}>Theatre Partner</button>
        </div>

        <div style={{ background: '#16213e', borderRadius: '8px', padding: '12px 16px', marginBottom: '1.5rem', border: '1px solid #1f3056' }}>
          <p style={{ margin: '0 0 8px', fontSize: '13px', color: '#aaa', fontWeight: '600' }}>Demo Accounts</p>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <button type="button" onClick={() => fillDemo('admin')} style={{ background: '#0f3460', border: '1px solid #1a4a8a', color: '#4dabf7', borderRadius: '6px', padding: '6px 12px', fontSize: '12px', cursor: 'pointer', fontWeight: '600' }}>
              Admin
            </button>
            <button type="button" onClick={() => fillDemo('partner')} style={{ background: '#0f3460', border: '1px solid #1a4a8a', color: '#40c057', borderRadius: '6px', padding: '6px 12px', fontSize: '12px', cursor: 'pointer', fontWeight: '600' }}>
              Partner
            </button>
          </div>
        </div>

        <form onSubmit={handleSubmit}>
          <input type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          <button type="submit" className="btn btn-primary full" disabled={loading}>
            {loading ? 'Logging in...' : loginType === 'partner' ? 'Login as Partner' : 'Login'}
          </button>
        </form>
        <p className="alt">Don't have an account? <Link to="/register">Sign up</Link></p>
      </div>
    </div>
  );
}
