import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';
import PinBox from '../components/PinBox';

export default function ProfilePage({ onUpdateUser }) {
  const [pinVerified, setPinVerified] = useState(false);
  const [activePanel, setActivePanel] = useState(null);
  const [profile, setProfile] = useState({ fullName: '', email: '', phoneNumber: '', citizenId: '', username: '', role: '' });
  const [accounts, setAccounts] = useState([]);
  const [savings, setSavings] = useState([]);
  const [pwdForm, setPwdForm] = useState({ oldPassword: '', newPassword: '' });
  const [accPinForm, setAccPinForm] = useState({ accountId: '', oldPin: '', newPin: '' });
  const [closingAccId, setClosingAccId] = useState(null);
  const [closePin, setClosePin] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    if (!pinVerified) return;
    axiosClient.get('/users/me').then((r) => setProfile(r.data));
    axiosClient.get('/accounts/me').then((r) => {
      setAccounts(r.data);
      if (r.data[0]) setAccPinForm((f) => ({ ...f, accountId: r.data[0].id }));
    });
    axiosClient.get('/savings/accounts/me').then((r) => setSavings(r.data));
  }, [pinVerified]);

  if (!pinVerified) {
    return <PinBox title="Xác thực mã PIN" onSuccess={() => setPinVerified(true)} />;
  }

  const handleSaveProfile = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.put('/users/me', {
        fullName: profile.fullName, email: profile.email,
        phoneNumber: profile.phoneNumber, citizenId: profile.citizenId
      });
      setMsg(data.message);
      const saved = JSON.parse(localStorage.getItem('user') || '{}');
      const updated = { ...saved, fullName: data.fullName, citizenId: data.citizenId };
      localStorage.setItem('user', JSON.stringify(updated));
      if (onUpdateUser) onUpdateUser(updated);
    } catch (e) { setErr(e.response?.data?.error || 'Cập nhật thất bại'); }
  };

  const handleChangePassword = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.put('/users/me/password', pwdForm);
      setMsg(data.message); setPwdForm({ oldPassword: '', newPassword: '' });
    } catch (e) { setErr(e.response?.data?.error || 'Đổi mật khẩu thất bại'); }
  };

  const handleChangeAccountPin = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.put(`/accounts/${accPinForm.accountId}/pin`, {
        oldPin: accPinForm.oldPin, newPin: accPinForm.newPin
      });
      setMsg(data.message); setAccPinForm((f) => ({ ...f, oldPin: '', newPin: '' }));
    } catch (e) { setErr(e.response?.data?.error || 'Đổi mã PIN thất bại'); }
  };

  const handleCloseAccount = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.post(`/accounts/${closingAccId}/close`, { pin: closePin });
      setMsg(data.message);
      setClosingAccId(null);
      setClosePin('');
      axiosClient.get('/accounts/me').then((r) => setAccounts(r.data));
    } catch (e) { setErr(e.response?.data?.error || 'Hủy tài khoản thất bại'); }
  };

  return (
    <div>
      <div className="card">
        <h3>Thông tin cá nhân</h3>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 12, fontSize: 14 }}>
          <div><b>Họ và tên:</b> {profile.fullName}</div>
          <div><b>Tên đăng nhập:</b> {profile.username}</div>
          <div><b>Email:</b> {profile.email}</div>
          <div><b>Số điện thoại:</b> {profile.phoneNumber}</div>
          <div><b>Số CCCD:</b> {profile.citizenId}</div>
          <div><b>Vai trò:</b> <span className="badge badge-ok">{profile.role}</span></div>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: 12, marginBottom: 18 }}>
        <button className={`tab-btn ${activePanel === 'accounts' ? 'active' : ''}`} style={{ padding: 14 }} onClick={() => { setActivePanel('accounts'); setMsg(''); setErr(''); }}>
          💳 Danh sách tài khoản ({accounts.length})
        </button>
        <button className={`tab-btn ${activePanel === 'savings' ? 'active' : ''}`} style={{ padding: 14 }} onClick={() => { setActivePanel('savings'); setMsg(''); setErr(''); }}>
          🏦 Danh sách sổ tiết kiệm ({savings.length})
        </button>
        <button className={`tab-btn ${activePanel === 'edit' ? 'active' : ''}`} style={{ padding: 14 }} onClick={() => { setActivePanel('edit'); setMsg(''); setErr(''); }}>
          ✏️ Chỉnh sửa hồ sơ
        </button>
        <button className={`tab-btn ${activePanel === 'security' ? 'active' : ''}`} style={{ padding: 14 }} onClick={() => { setActivePanel('security'); setMsg(''); setErr(''); }}>
          🔐 Bảo mật & Mã PIN
        </button>
      </div>

      {activePanel === 'accounts' && (
        <div className="card">
          <h3>Danh sách tài khoản</h3>
          {msg && <div className="msg-ok">{msg}</div>}
          {err && <div className="msg-err">{err}</div>}
          <table>
            <thead><tr><th>Số tài khoản</th><th>Số dư</th><th>Loại tiền</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
            <tbody>
              {accounts.map((a) => (
                <tr key={a.id}>
                  <td><b>{a.accountNumber}</b></td>
                  <td>{Number(a.balance).toLocaleString('vi-VN')} VND</td>
                  <td>{a.currency}</td>
                  <td><span className={`badge ${a.status === 'ACTIVE' ? 'badge-ok' : ''}`}>{a.status}</span></td>
                  <td>
                    {a.status === 'ACTIVE' && (
                      <button className="btn btn-danger" style={{ padding: '5px 10px', fontSize: 12 }} onClick={() => { setClosingAccId(a.id); setClosePin(''); setMsg(''); setErr(''); }}>
                        Hủy tài khoản
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {closingAccId && (
            <form onSubmit={handleCloseAccount} style={{ marginTop: 16, padding: 14, background: '#fef2f2', border: '1px solid #fecaca', borderRadius: 8, maxWidth: 400 }}>
              <label>Nhập mã PIN tài khoản để xác nhận hủy</label>
              <div style={{ display: 'flex', gap: 8 }}>
                <input type="password" maxLength={6} value={closePin} onChange={(e) => setClosePin(e.target.value)} style={{ margin: 0 }} required />
                <button className="btn btn-danger" type="submit">Xác nhận</button>
                <button className="btn btn-secondary" type="button" onClick={() => setClosingAccId(null)}>Hủy bỏ</button>
              </div>
            </form>
          )}
        </div>
      )}

      {activePanel === 'savings' && (
        <div className="card">
          <h3>Danh sách sổ tiết kiệm</h3>
          {savings.length === 0 ? <p style={{ color: '#64748b' }}>Chưa có sổ tiết kiệm.</p> : (
            <table>
              <thead><tr><th>Mã sổ</th><th>Tiền gốc</th><th>Lãi suất</th><th>Lãi dự kiến</th><th>Đáo hạn</th><th>Trạng thái</th></tr></thead>
              <tbody>
                {savings.map((s) => (
                  <tr key={s.id}>
                    <td><b>{s.savingsCode}</b></td>
                    <td>{Number(s.principalAmount).toLocaleString('vi-VN')} VND</td>
                    <td>{s.interestRate}% ({s.termMonths}T)</td>
                    <td>{Number(s.estimatedInterest).toLocaleString('vi-VN')} VND</td>
                    <td>{s.maturityDate}</td>
                    <td><span className="badge">{s.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

      {activePanel === 'edit' && (
        <div className="card" style={{ maxWidth: 540 }}>
          <h3>Cập nhật thông tin cá nhân</h3>
          <form onSubmit={handleSaveProfile}>
            <label>Họ và tên</label>
            <input value={profile.fullName} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} required />
            <label>Email</label>
            <input type="email" value={profile.email} onChange={(e) => setProfile({ ...profile, email: e.target.value })} required />
            <label>Số điện thoại</label>
            <input value={profile.phoneNumber} onChange={(e) => setProfile({ ...profile, phoneNumber: e.target.value })} />
            <label>Số CCCD</label>
            <input value={profile.citizenId} onChange={(e) => setProfile({ ...profile, citizenId: e.target.value })} />
            {msg && <div className="msg-ok">{msg}</div>}
            {err && <div className="msg-err">{err}</div>}
            <button className="btn" type="submit">Lưu thay đổi</button>
          </form>
        </div>
      )}

      {activePanel === 'security' && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: 16 }}>
          <div className="card">
            <h3>Đổi mật khẩu đăng nhập</h3>
            <form onSubmit={handleChangePassword}>
              <label>Mật khẩu hiện tại</label>
              <input type="password" value={pwdForm.oldPassword} onChange={(e) => setPwdForm({ ...pwdForm, oldPassword: e.target.value })} required />
              <label>Mật khẩu mới</label>
              <input type="password" value={pwdForm.newPassword} onChange={(e) => setPwdForm({ ...pwdForm, newPassword: e.target.value })} required />
              <button className="btn" type="submit">Cập nhật mật khẩu</button>
            </form>
          </div>
          <div className="card">
            <h3>Đổi mã PIN theo từng tài khoản</h3>
            <form onSubmit={handleChangeAccountPin}>
              <label>Chọn tài khoản</label>
              <select value={accPinForm.accountId} onChange={(e) => setAccPinForm({ ...accPinForm, accountId: e.target.value })}>
                {accounts.map((a) => <option key={a.id} value={a.id}>{a.accountNumber}</option>)}
              </select>
              <label>Mã PIN hiện tại</label>
              <input type="password" maxLength={6} value={accPinForm.oldPin} onChange={(e) => setAccPinForm({ ...accPinForm, oldPin: e.target.value })} required />
              <label>Mã PIN mới (6 chữ số)</label>
              <input type="password" maxLength={6} value={accPinForm.newPin} onChange={(e) => setAccPinForm({ ...accPinForm, newPin: e.target.value })} required />
              <button className="btn" type="submit">Cập nhật mã PIN</button>
            </form>
          </div>
          {(msg || err) && (
            <div style={{ gridColumn: '1 / -1' }}>
              {msg && <div className="msg-ok">{msg}</div>}
              {err && <div className="msg-err">{err}</div>}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
