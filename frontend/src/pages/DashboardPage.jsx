import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';
import PinBox from '../components/PinBox';

export default function DashboardPage() {
  const [accounts, setAccounts] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [qrPayload, setQrPayload] = useState('');
  const [unlocked, setUnlocked] = useState(false);
  const [showPinPrompt, setShowPinPrompt] = useState(false);

  useEffect(() => {
    axiosClient.get('/accounts/me').then((res) => setAccounts(res.data));
    axiosClient.get('/notifications/me').then((res) => setNotifications(res.data));
  }, []);

  const maskAccount = (num) => num ? `${num.slice(0, 2)}••••••${num.slice(-2)}` : '••••••••';

  const showQr = async (id) => {
    const { data } = await axiosClient.get(`/accounts/${id}/qr`);
    setQrPayload(data.qrPayload);
  };

  return (
    <div>
      {!unlocked && showPinPrompt && (
        <PinBox title="Nhập mã PIN" onSuccess={() => { setUnlocked(true); setShowPinPrompt(false); }} />
      )}

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <h3 style={{ margin: 0 }}>Tài khoản thanh toán</h3>
          {!unlocked ? (
            <button className="btn" onClick={() => setShowPinPrompt((v) => !v)}>
              {showPinPrompt ? 'Đóng' : '🔓 Mở khóa bằng mã PIN'}
            </button>
          ) : (
            <button className="btn btn-secondary" onClick={() => { setUnlocked(false); setQrPayload(''); }}>
              🔒 Ẩn số dư
            </button>
          )}
        </div>

        {accounts.map((acc) => (
          <div key={acc.id} className="account-card">
            <div>
              <div style={{ fontSize: 13, opacity: 0.85 }}>Số tài khoản</div>
              <div style={{ fontSize: 18, fontWeight: 700, letterSpacing: 1, marginTop: 2 }}>
                {unlocked ? acc.accountNumber : maskAccount(acc.accountNumber)}
              </div>
              <div style={{ fontSize: 26, fontWeight: 800, marginTop: 10 }}>
                {unlocked ? `${Number(acc.balance).toLocaleString('vi-VN')} ${acc.currency}` : '•••••••• VND'}
              </div>
            </div>
            {unlocked && (
              <button className="btn" style={{ background: 'rgba(255,255,255,0.2)', border: '1px solid rgba(255,255,255,0.35)' }} onClick={() => showQr(acc.id)}>
                Mã QR nhận tiền
              </button>
            )}
          </div>
        ))}

        {unlocked && qrPayload && (
          <div style={{ marginTop: 12, padding: 14, background: '#f8fafc', border: '1px dashed #94a3b8', borderRadius: 10 }}>
            <b>Mã QR nội bộ:</b> <code>{qrPayload}</code>
          </div>
        )}
      </div>

      <div className="card">
        <h3>Thông báo gần đây</h3>
        {notifications.length === 0 ? <p style={{ color: '#64748b' }}>Chưa có thông báo.</p> : (
          <ul style={{ paddingLeft: 18, margin: 0 }}>
            {notifications.slice(0, 5).map((n) => (
              <li key={n.id} style={{ marginBottom: 8, fontSize: 14 }}>
                <b>{n.title}:</b> {unlocked ? n.message : '••••••••••••'}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
