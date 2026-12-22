import { useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function SettingsPage() {
  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const handleChangePassword = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.put('/users/me/password', { oldPassword, newPassword });
      setMsg(data.message);
      setOldPassword(''); setNewPassword('');
    } catch (e) {
      setErr(e.response?.data?.error || 'Đổi mật khẩu thất bại');
    }
  };

  return (
    <div className="card" style={{ maxWidth: 520 }}>
      <h3>Cài đặt bảo mật & tài khoản (Settings)</h3>
      <form onSubmit={handleChangePassword}>
        <label>Mật khẩu hiện tại</label>
        <input type="password" value={oldPassword} onChange={(e) => setOldPassword(e.target.value)} required />
        <label>Mật khẩu mới (tối thiểu 6 ký tự)</label>
        <input type="password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required />
        {msg && <div className="msg-ok">{msg}</div>}
        {err && <div className="msg-err">{err}</div>}
        <button className="btn" type="submit">Đổi mật khẩu</button>
      </form>
    </div>
  );
}
