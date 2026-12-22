import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import axiosClient from '../api/axiosClient';

export default function RegisterPage({ onLogin }) {
  const [form, setForm] = useState({
    username: '', password: '', pin: '', fullName: '', email: '', phoneNumber: '', citizenId: ''
  });
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const { data } = await axiosClient.post('/auth/register', form);
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data));
      onLogin(data);
      navigate('/');
    } catch (err) {
      setError(err.response?.data?.error || 'Đăng ký thất bại');
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'linear-gradient(135deg, #0b2545 0%, #1d4ed8 100%)', padding: 16 }}>
      <div className="card" style={{ width: '100%', maxWidth: 460, margin: 0, padding: 28 }}>
        <h2 style={{ margin: '0 0 18px', color: '#0b2545', textAlign: 'center' }}>Mở tài khoản MiniBank</h2>
        <form onSubmit={handleSubmit}>
          <label>Họ và tên</label>
          <input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
          <label>Tên đăng nhập</label>
          <input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required />
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div>
              <label>Mật khẩu</label>
              <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
            </div>
            <div>
              <label>Mã PIN (6 chữ số)</label>
              <input type="password" maxLength={6} value={form.pin} onChange={(e) => setForm({ ...form, pin: e.target.value })} placeholder="••••••" required />
            </div>
          </div>
          <label>Email</label>
          <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div>
              <label>Số điện thoại</label>
              <input value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} required />
            </div>
            <div>
              <label>Số CCCD</label>
              <input value={form.citizenId} onChange={(e) => setForm({ ...form, citizenId: e.target.value })} required />
            </div>
          </div>
          {error && <div className="msg-err">{error}</div>}
          <button className="btn" type="submit" style={{ width: '100%' }}>Đăng ký</button>
        </form>
        <p style={{ textAlign: 'center', marginTop: 16, marginBottom: 0, fontSize: 14, color: '#64748b' }}>
          Đã có tài khoản? <Link to="/login" style={{ color: '#2563eb', fontWeight: 600, textDecoration: 'none' }}>Đăng nhập</Link>
        </p>
      </div>
    </div>
  );
}
