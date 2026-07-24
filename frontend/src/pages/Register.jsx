import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { api } from '../api';

const demoAccounts = {
  admin: { email: 'admin@psmovies.com', password: 'admin123' },
  partner: { email: 'partner@psmovies.com', password: 'partner123' },
};

export default function Register() {
  const [registerType, setRegisterType] = useState('customer');
  const [form, setForm] = useState({ email: '', phone: '', password: '', firstName: '', lastName: '', city: '' });
  const [partnerForm, setPartnerForm] = useState({ companyName: '', contactPerson: '', email: '', phone: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });
  const updatePartner = (field) => (e) => setPartnerForm({ ...partnerForm, [field]: e.target.value });

  const fillDemo = (type) => {
    const demo = demoAccounts[type];
    if (type === 'admin') {
      setRegisterType('customer');
      setForm({ ...form, email: demo.email, password: demo.password, firstName: 'Admin', phone: '9999999999' });
    } else {
      setRegisterType('partner');
      setPartnerForm({ companyName: 'PVR Cinemas', contactPerson: 'Rajesh Kumar', email: demo.email, phone: '9888888888', password: demo.password });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      if (registerType === 'partner') {
        const res = await api.registerPartner(partnerForm);
        localStorage.setItem('token', res.data.token);
        localStorage.setItem('user', JSON.stringify(res.data.user));
        navigate('/partner');
      } else {
        await register(form);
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
        <h1>Sign Up</h1>
        {error && <p className="error">{error}</p>}

        <div style={{ background: '#16213e', borderRadius: '8px', padding: '12px 16px', marginBottom: '1.5rem', border: '1px solid #1f3056' }}>
          <p style={{ margin: '0 0 8px', fontSize: '13px', color: '#aaa', fontWeight: '600' }}>Quick Login — Demo Accounts</p>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <button type="button" onClick={() => fillDemo('admin')} style={{ background: '#0f3460', border: '1px solid #1a4a8a', color: '#4dabf7', borderRadius: '6px', padding: '6px 12px', fontSize: '12px', cursor: 'pointer', fontWeight: '600' }}>
              Admin
            </button>
            <button type="button" onClick={() => fillDemo('partner')} style={{ background: '#0f3460', border: '1px solid #1a4a8a', color: '#40c057', borderRadius: '6px', padding: '6px 12px', fontSize: '12px', cursor: 'pointer', fontWeight: '600' }}>
              Partner
            </button>
          </div>
        </div>

        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
          <button type="button" onClick={() => setRegisterType('customer')} className={`btn ${registerType === 'customer' ? 'btn-primary' : ''}`} style={{ flex: 1 }}>Customer</button>
          <button type="button" onClick={() => setRegisterType('partner')} className={`btn ${registerType === 'partner' ? 'btn-primary' : ''}`} style={{ flex: 1 }}>Theatre Partner</button>
        </div>
        <form onSubmit={handleSubmit}>
          {registerType === 'partner' ? (
            <>
              <input type="text" placeholder="Company Name" value={partnerForm.companyName} onChange={updatePartner('companyName')} required />
              <input type="text" placeholder="Contact Person" value={partnerForm.contactPerson} onChange={updatePartner('contactPerson')} required />
              <input type="email" placeholder="Email" value={partnerForm.email} onChange={updatePartner('email')} required />
              <input type="tel" placeholder="Phone" value={partnerForm.phone} onChange={updatePartner('phone')} required />
              <input type="password" placeholder="Password (min 6 chars)" value={partnerForm.password} onChange={updatePartner('password')} required minLength={6} />
            </>
          ) : (
            <>
              <input type="text" placeholder="First Name" value={form.firstName} onChange={update('firstName')} required />
              <input type="text" placeholder="Last Name" value={form.lastName} onChange={update('lastName')} />
              <input type="email" placeholder="Email" value={form.email} onChange={update('email')} required />
              <input type="tel" placeholder="Phone" value={form.phone} onChange={update('phone')} required />
              <input type="text" placeholder="City" value={form.city} onChange={update('city')} />
              <input type="password" placeholder="Password" value={form.password} onChange={update('password')} required />
            </>
          )}
          <button type="submit" className="btn btn-primary full" disabled={loading}>
            {loading ? 'Creating account...' : registerType === 'partner' ? 'Register as Partner' : 'Sign Up'}
          </button>
        </form>
        <p className="alt">Already have an account? <Link to="/login">Login</Link></p>
      </div>
    </div>
  );
}
