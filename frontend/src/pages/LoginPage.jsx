import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import axiosClient from '../api/axiosClient';

export default function LoginPage({ onLogin }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const { data } = await axiosClient.post('/auth/login', { username, password });
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data));
      onLogin(data);
      navigate(data.role === 'ADMIN' ? '/admin' : '/');
    } catch (err) {
      setError(err.response?.data?.error || 'Đăng nhập thất bại');
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'linear-gradient(135deg, #0b2545 0%, #1d4ed8 100%)', padding: 16 }}>
      <div className="card" style={{ width: '100%', maxWidth: 400, margin: 0, padding: 30 }}>
        <h2 style={{ margin: '0 0 20px', color: '#0b2545', textAlign: 'center' }}>MiniBank</h2>
        <form onSubmit={handleSubmit}>
          <label>Tên đăng nhập</label>
          <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="Nhập tên đăng nhập" required />
          <label>Mật khẩu</label>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Nhập mật khẩu" required />
          {error && <div className="msg-err">{error}</div>}
          <button className="btn" type="submit" style={{ width: '100%', marginTop: 4 }}>Đăng nhập</button>
        </form>
        <p style={{ textAlign: 'center', marginTop: 18, marginBottom: 0, fontSize: 14, color: '#64748b' }}>
          Chưa có tài khoản? <Link to="/register" style={{ color: '#2563eb', fontWeight: 600, textDecoration: 'none' }}>Đăng ký ngay</Link>
        </p>
      </div>
    </div>
  );
}
