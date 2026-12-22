import { useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function PinBox({ title = 'Xác thực mã PIN', onSuccess }) {
  const [pin, setPin] = useState('');
  const [err, setErr] = useState('');
  const [loading, setLoading] = useState(false);

  const handleVerify = async (e) => {
    e.preventDefault();
    setErr('');
    setLoading(true);
    try {
      await axiosClient.post('/users/me/verify-pin', { pin });
      onSuccess();
    } catch (error) {
      setErr(error.response?.data?.error || 'Mã PIN không chính xác');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card" style={{ maxWidth: 400, margin: '24px auto', textAlign: 'center' }}>
      <div style={{ fontSize: 30, marginBottom: 8 }}>🔒</div>
      <h3 style={{ marginBottom: 14 }}>{title}</h3>
      <form onSubmit={handleVerify}>
        <input
          type="password"
          maxLength={6}
          placeholder="••••••"
          value={pin}
          onChange={(e) => setPin(e.target.value)}
          style={{ textAlign: 'center', fontSize: 22, letterSpacing: 12, fontWeight: 700 }}
          required
        />
        {err && <div className="msg-err">{err}</div>}
        <button className="btn" type="submit" disabled={loading} style={{ width: '100%' }}>
          {loading ? 'Đang xác thực...' : 'Xác nhận'}
        </button>
      </form>
    </div>
  );
}
