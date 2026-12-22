import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function AdminDashboardPage() {
  const [tab, setTab] = useState('savings'); // savings | topups | logs
  const [citizenId, setCitizenId] = useState('001203000001');
  const [customerData, setCustomerData] = useState(null);
  const [products, setProducts] = useState([]);
  const [openForm, setOpenForm] = useState({ bankAccountId: '', savingsProductId: '', principalAmount: '2000000' });
  const [topUps, setTopUps] = useState([]);
  const [logs, setLogs] = useState([]);
  const [closingAccId, setClosingAccId] = useState(null);
  const [closePin, setClosePin] = useState('');
  const [broadcastForm, setBroadcastForm] = useState({ type: 'SYSTEM', title: '', message: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAdminData = () => {
    axiosClient.get('/admin/topups').then((r) => setTopUps(r.data));
    axiosClient.get('/admin/audit-logs').then((r) => setLogs(r.data));
    axiosClient.get('/savings/products').then((r) => {
      setProducts(r.data);
      if (r.data[0] && !openForm.savingsProductId) setOpenForm((f) => ({ ...f, savingsProductId: r.data[0].id }));
    });
  };

  useEffect(() => { loadAdminData(); }, []);

  const searchCustomer = async (e) => {
    if (e) e.preventDefault();
    setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.get(`/admin/accounts/search?citizenId=${citizenId}`);
      setCustomerData(data);
      if (data.accounts.length > 0) {
        setOpenForm((f) => ({ ...f, bankAccountId: data.accounts[0].id }));
      }
    } catch (error) {
      setCustomerData(null);
      setErr(error.response?.data?.error || 'Không tìm thấy khách hàng');
    }
  };

  const handleOpenSavings = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.post('/admin/savings/open', {
        bankAccountId: Number(openForm.bankAccountId),
        savingsProductId: Number(openForm.savingsProductId),
        principalAmount: Number(openForm.principalAmount)
      });
      setMsg(`Đã mở sổ tiết kiệm ${data.savingsCode} thành công cho khách hàng!`);
      searchCustomer();
      loadAdminData();
    } catch (error) {
      setErr(error.response?.data?.error || 'Mở sổ thất bại');
    }
  };

  const handleSavingsAction = async (id, action) => {
    setMsg(''); setErr('');
    try {
      await axiosClient.post(`/admin/savings/${id}/${action}`);
      setMsg(action === 'settle' ? 'Đã tất toán & rút lãi sổ tiết kiệm!' : 'Đã hủy sổ tiết kiệm & hoàn gốc!');
      searchCustomer();
      loadAdminData();
    } catch (error) {
      setErr(error.response?.data?.error || 'Thao tác thất bại');
    }
  };

  const handleTopUpAction = async (id, action) => {
    setMsg(''); setErr('');
    await axiosClient.post(`/admin/topups/${id}/${action}`);
    setMsg(`Đã ${action === 'confirm' ? 'xác nhận' : 'từ chối'} yêu cầu #${id}`);
    loadAdminData();
  };

  const handleCloseAccount = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.post(`/accounts/${closingAccId}/close`, { pin: closePin });
      setMsg(data.message);
      setClosingAccId(null);
      setClosePin('');
      searchCustomer();
    } catch (error) {
      setErr(error.response?.data?.error || 'Hủy tài khoản thất bại');
    }
  };

  const handleBroadcast = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.post('/admin/notifications/broadcast', broadcastForm);
      setMsg(data.message);
      setBroadcastForm({ type: 'SYSTEM', title: '', message: '' });
      loadAdminData();
    } catch (error) {
      setErr(error.response?.data?.error || 'Gửi thông báo thất bại');
    }
  };

  return (
    <div>
      <div className="tabs">
        <button className={`tab-btn ${tab === 'savings' ? 'active' : ''}`} onClick={() => setTab('savings')}>Tra cứu CCCD & Sổ tiết kiệm</button>
        <button className={`tab-btn ${tab === 'topups' ? 'active' : ''}`} onClick={() => setTab('topups')}>Duyệt nạp tiền ({topUps.filter((t) => t.status === 'PENDING').length})</button>
        <button className={`tab-btn ${tab === 'broadcast' ? 'active' : ''}`} onClick={() => setTab('broadcast')}>Gửi thông báo hệ thống</button>
        <button className={`tab-btn ${tab === 'logs' ? 'active' : ''}`} onClick={() => setTab('logs')}>Nhật ký quản trị</button>
      </div>

      {msg && <div className="msg-ok">{msg}</div>}
      {err && <div className="msg-err">{err}</div>}

      {tab === 'savings' && (
        <div>
          <div className="card">
            <h3>Tra cứu tài khoản khách hàng theo Số CCCD</h3>
            <form onSubmit={searchCustomer} style={{ display: 'flex', gap: 10 }}>
              <input value={citizenId} onChange={(e) => setCitizenId(e.target.value)} placeholder="Nhập số CCCD khách hàng..." required style={{ margin: 0 }} />
              <button className="btn" type="submit" style={{ whiteSpace: 'nowrap' }}>Tra cứu</button>
            </form>
          </div>

          {customerData && (
            <>
              <div className="card">
                <h3>Khách hàng: {customerData.customerName} (CCCD: {customerData.citizenId})</h3>
                <h4>1. Danh sách tài khoản thanh toán</h4>
                <table>
                  <thead><tr><th>Số tài khoản</th><th>Số dư khả dụng</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                  <tbody>
                    {customerData.accounts.map((a) => (
                      <tr key={a.id}>
                        <td><b>{a.accountNumber}</b></td>
                        <td>{Number(a.balance).toLocaleString('vi-VN')} VND</td>
                        <td><span className={`badge ${a.status === 'ACTIVE' ? 'badge-ok' : ''}`}>{a.status}</span></td>
                        <td>
                          {a.status === 'ACTIVE' && (
                            <button className="btn btn-danger" style={{ padding: '5px 10px', fontSize: 12 }} onClick={() => { setClosingAccId(a.id); setClosePin(''); }}>
                              Hủy tài khoản
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>

                {closingAccId && (
                  <form onSubmit={handleCloseAccount} style={{ marginTop: 12, padding: 14, background: '#fef2f2', border: '1px solid #fecaca', borderRadius: 8, maxWidth: 440 }}>
                    <label>Nhập mã PIN của chủ tài khoản để xác nhận hủy</label>
                    <div style={{ display: 'flex', gap: 8 }}>
                      <input type="password" maxLength={6} value={closePin} onChange={(e) => setClosePin(e.target.value)} style={{ margin: 0 }} required />
                      <button className="btn btn-danger" type="submit">Xác nhận</button>
                      <button className="btn btn-secondary" type="button" onClick={() => setClosingAccId(null)}>Hủy bỏ</button>
                    </div>
                  </form>
                )}

                <h4 style={{ marginTop: 20 }}>2. Mở sổ tiết kiệm mới theo yêu cầu khách hàng</h4>
                <form onSubmit={handleOpenSavings} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: 12, alignItems: 'end' }}>
                  <div>
                    <label>Tài khoản trích tiền</label>
                    <select value={openForm.bankAccountId} onChange={(e) => setOpenForm({ ...openForm, bankAccountId: e.target.value })}>
                      {customerData.accounts.map((a) => <option key={a.id} value={a.id}>{a.accountNumber} ({Number(a.balance).toLocaleString('vi-VN')} VND)</option>)}
                    </select>
                  </div>
                  <div>
                    <label>Gói tiết kiệm</label>
                    <select value={openForm.savingsProductId} onChange={(e) => setOpenForm({ ...openForm, savingsProductId: e.target.value })}>
                      {products.map((p) => <option key={p.id} value={p.id}>{p.productName} ({p.interestRate}%)</option>)}
                    </select>
                  </div>
                  <div>
                    <label>Số tiền gửi gốc (VND)</label>
                    <input type="number" min="1000000" value={openForm.principalAmount} onChange={(e) => setOpenForm({ ...openForm, principalAmount: e.target.value })} required />
                  </div>
                  <button className="btn" type="submit" style={{ height: 40, marginBottom: 12 }}>Mở sổ tiết kiệm</button>
                </form>

                <h4 style={{ marginTop: 20 }}>3. Sổ tiết kiệm hiện có (Tất toán / Rút lãi / Hủy sổ)</h4>
                {customerData.savingsAccounts.length === 0 ? <p>Khách hàng chưa có sổ tiết kiệm nào.</p> : (
                  <table>
                    <thead><tr><th>Mã sổ</th><th>Tiền gốc</th><th>Lãi dự kiến</th><th>Đáo hạn</th><th>Trạng thái</th><th>Thao tác nhân viên</th></tr></thead>
                    <tbody>
                      {customerData.savingsAccounts.map((s) => (
                        <tr key={s.id}>
                          <td><b>{s.savingsCode}</b></td>
                          <td>{Number(s.principalAmount).toLocaleString('vi-VN')} VND</td>
                          <td>{Number(s.estimatedInterest).toLocaleString('vi-VN')} VND</td>
                          <td>{s.maturityDate}</td>
                          <td><span className="badge">{s.status}</span></td>
                          <td>
                            {s.status === 'ACTIVE' && (
                              <>
                                <button className="btn btn-success" onClick={() => handleSavingsAction(s.id, 'settle')} style={{ marginRight: 6 }}>Tất toán / Rút lãi</button>
                                <button className="btn btn-danger" onClick={() => handleSavingsAction(s.id, 'cancel')}>Hủy sổ</button>
                              </>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                )}
              </div>
            </>
          )}
        </div>
      )}

      {tab === 'topups' && (
        <div className="card">
          <h3>Quản lý yêu cầu nạp tiền mô phỏng</h3>
          <table>
            <thead><tr><th>Mã YC</th><th>Số tiền</th><th>Trạng thái</th><th>Hành động</th></tr></thead>
            <tbody>
              {topUps.map((t) => (
                <tr key={t.id}>
                  <td>{t.requestCode}</td>
                  <td>{Number(t.amount).toLocaleString('vi-VN')} VND</td>
                  <td>{t.status}</td>
                  <td>
                    {t.status === 'PENDING' && (
                      <>
                        <button className="btn btn-success" onClick={() => handleTopUpAction(t.id, 'confirm')} style={{ marginRight: 6 }}>Duyệt</button>
                        <button className="btn btn-danger" onClick={() => handleTopUpAction(t.id, 'reject')}>Từ chối</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'broadcast' && (
        <div className="card" style={{ maxWidth: 620 }}>
          <h3>Gửi thông báo tới toàn bộ khách hàng</h3>
          <form onSubmit={handleBroadcast}>
            <label>Loại thông báo</label>
            <select value={broadcastForm.type} onChange={(e) => setBroadcastForm({ ...broadcastForm, type: e.target.value })}>
              <option value="SYSTEM">Bảo trì / Nâng cấp hệ thống</option>
              <option value="PROMOTION">Ưu đãi / Khuyến mãi</option>
              <option value="ANNOUNCEMENT">Thông báo chung</option>
            </select>
            <label>Tiêu đề thông báo</label>
            <input value={broadcastForm.title} onChange={(e) => setBroadcastForm({ ...broadcastForm, title: e.target.value })} required />
            <label>Nội dung chi tiết</label>
            <textarea
              rows={4}
              value={broadcastForm.message}
              onChange={(e) => setBroadcastForm({ ...broadcastForm, message: e.target.value })}
              style={{ width: '100%', padding: '10px 12px', marginBottom: 14, border: '1px solid #cbd5e1', borderRadius: 8, fontSize: 14, fontFamily: 'inherit' }}
              required
            />
            <button className="btn" type="submit">Gửi thông báo toàn hệ thống</button>
          </form>
        </div>
      )}

      {tab === 'logs' && (
        <div className="card">
          <h3>Nhật ký quản trị (Audit Logs)</h3>
          <table>
            <thead><tr><th>Hành động</th><th>Đối tượng</th><th>Chi tiết</th></tr></thead>
            <tbody>
              {logs.map((l) => (
                <tr key={l.id}><td>{l.action}</td><td>{l.targetType} #{l.targetId}</td><td>{l.details}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
