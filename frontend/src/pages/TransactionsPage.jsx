import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

const BANKS = [
  'MiniBank (Nội bộ)',
  'Vietcombank (VCB) - Ngân hàng Ngoại thương Việt Nam',
  'VietinBank (CTG) - Ngân hàng Công thương Việt Nam',
  'BIDV - Ngân hàng Đầu tư và Phát triển Việt Nam',
  'Agribank - Ngân hàng Nông nghiệp và Phát triển Nông thôn',
  'Techcombank (TCB) - Ngân hàng Kỹ thương Việt Nam',
  'MB Bank (MBB) - Ngân hàng Quân đội',
  'VPBank - Ngân hàng Việt Nam Thịnh Vượng',
  'ACB - Ngân hàng Á Châu',
  'Sacombank - Ngân hàng Sài Gòn Thương Tín',
  'TPBank - Ngân hàng Tiên Phong',
  'HDBank - Ngân hàng Phát triển TP.HCM',
  'VIB - Ngân hàng Quốc tế',
  'SHB - Ngân hàng Sài Gòn - Hà Nội',
  'MSB - Ngân hàng Hàng Hải Việt Nam',
  'OCB - Ngân hàng Phương Đông',
  'Eximbank - Ngân hàng Xuất Nhập khẩu Việt Nam',
  'SeABank - Ngân hàng Đông Nam Á',
  'LPBank - Ngân hàng Lộc Phát Việt Nam',
  'Nam A Bank - Ngân hàng Nam Á'
];
const QUICK_AMOUNTS = [100000, 200000, 500000, 1000000, 2000000];

export default function TransactionsPage() {
  const [tab, setTab] = useState('transfer');
  const [accounts, setAccounts] = useState([]);
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [fromAccountId, setFromAccountId] = useState('');
  const [bankName, setBankName] = useState('MiniBank (Nội bộ)');
  const [showBankDropdown, setShowBankDropdown] = useState(false);
  const [toAccountNumber, setToAccountNumber] = useState('');
  const [recipientName, setRecipientName] = useState('');
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('');
  const [showQrScan, setShowQrScan] = useState(false);
  const [qrInput, setQrInput] = useState('');
  const [topUpAmount, setTopUpAmount] = useState('');
  const [topUpNote, setTopUpNote] = useState('');
  const [history, setHistory] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = () => {
    axiosClient.get('/accounts/me').then((res) => {
      setAccounts(res.data);
      if (res.data.length > 0 && !fromAccountId) setFromAccountId(res.data[0].id);
    });
    axiosClient.get('/beneficiaries').then((res) => setBeneficiaries(res.data));
    axiosClient.get('/transactions').then((res) => setHistory(res.data));
  };

  useEffect(() => { loadAll(); }, []);

  const verifyRecipient = async () => {
    setErr(''); setRecipientName('');
    if (!toAccountNumber.trim()) return;
    try {
      const { data } = await axiosClient.get(`/accounts/verify?accountNumber=${toAccountNumber.trim()}`);
      setRecipientName(data.fullName);
    } catch (e) {
      setErr(e.response?.data?.error || 'Không tìm thấy tài khoản người nhận');
    }
  };

  const handleParseQr = () => {
    setErr('');
    const parts = qrInput.trim().split(':');
    if (parts.length >= 2 && parts[0] === 'MINIBANK') {
      setBankName(BANKS[0]);
      setToAccountNumber(parts[1]);
      if (parts[2]) setRecipientName(parts[2]);
      setShowQrScan(false);
      setQrInput('');
    } else {
      setErr('Mã QR không hợp lệ');
    }
  };

  const handleSaveBeneficiary = async () => {
    setErr(''); setMsg('');
    try {
      await axiosClient.post('/beneficiaries', {
        bankName,
        accountNumber: toAccountNumber,
        accountHolderName: recipientName || toAccountNumber
      });
      setMsg('Đã lưu người nhận vào danh bạ');
      loadAll();
    } catch (e) {
      setErr(e.response?.data?.error || 'Không thể lưu người nhận');
    }
  };

  const handleDeleteBeneficiary = async (id, e) => {
    e.stopPropagation();
    await axiosClient.delete(`/beneficiaries/${id}`);
    loadAll();
  };

  const handleTransfer = async (e) => {
    e.preventDefault(); setErr(''); setMsg('');
    try {
      const { data } = await axiosClient.post('/transfers',
        { fromAccountId: Number(fromAccountId), toAccountNumber, amount: Number(amount), description: description || 'Chuyen tien' },
        { headers: { 'Idempotency-Key': crypto.randomUUID() } }
      );
      setMsg(`Chuyển tiền thành công • Mã GD: ${data.transactionCode}`);
      setAmount('');
      loadAll();
    } catch (e) {
      setErr(e.response?.data?.error || 'Giao dịch thất bại');
    }
  };

  const handleTopUp = async (e) => {
    e.preventDefault(); setErr(''); setMsg('');
    try {
      const { data } = await axiosClient.post('/topups', {
        accountId: Number(fromAccountId), amount: Number(topUpAmount), note: topUpNote
      });
      setMsg(`Đã gửi yêu cầu nạp tiền ${data.requestCode}`);
      setTopUpAmount('');
    } catch (e) {
      setErr(e.response?.data?.error || 'Gửi yêu cầu thất bại');
    }
  };

  return (
    <div>
      <div className="tabs">
        <button className={`tab-btn ${tab === 'transfer' ? 'active' : ''}`} onClick={() => { setTab('transfer'); setMsg(''); setErr(''); }}>Chuyển tiền</button>
        <button className={`tab-btn ${tab === 'topup' ? 'active' : ''}`} onClick={() => { setTab('topup'); setMsg(''); setErr(''); }}>Nạp tiền</button>
        <button className={`tab-btn ${tab === 'history' ? 'active' : ''}`} onClick={() => { setTab('history'); loadAll(); }}>Lịch sử giao dịch</button>
      </div>

      {tab === 'transfer' && (
        <div className="transfer-grid">
          <div className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
              <h3 style={{ margin: 0 }}>Chuyển tiền nhanh 24/7</h3>
              <button type="button" className="btn btn-outline" onClick={() => setShowQrScan((v) => !v)}>
                📷 Quét mã QR
              </button>
            </div>

            {showQrScan && (
              <div style={{ background: '#f8fafc', border: '1px solid #cbd5e1', borderRadius: 10, padding: 14, marginBottom: 16 }}>
                <label>Chuỗi mã QR nhận tiền</label>
                <div style={{ display: 'flex', gap: 8 }}>
                  <input value={qrInput} onChange={(e) => setQrInput(e.target.value)} style={{ margin: 0 }} />
                  <button type="button" className="btn" onClick={handleParseQr}>Áp dụng</button>
                </div>
              </div>
            )}

            <form onSubmit={handleTransfer}>
              <label>Tài khoản nguồn</label>
              <select value={fromAccountId} onChange={(e) => setFromAccountId(e.target.value)}>
                {accounts.map((a) => (
                  <option key={a.id} value={a.id}>{a.accountNumber} — {Number(a.balance).toLocaleString('vi-VN')} VND</option>
                ))}
              </select>

              <label>Ngân hàng thụ hưởng</label>
              <div style={{ position: 'relative', marginBottom: 14 }}>
                <input
                  value={bankName}
                  onFocus={() => setShowBankDropdown(true)}
                  onBlur={() => setTimeout(() => setShowBankDropdown(false), 150)}
                  onChange={(e) => { setBankName(e.target.value); setShowBankDropdown(true); }}
                  style={{ margin: 0 }}
                  required
                />
                {showBankDropdown && (
                  <div style={{
                    position: 'absolute', top: '100%', left: 0, right: 0, zIndex: 20,
                    background: '#fff', border: '1px solid #cbd5e1', borderRadius: 8,
                    maxHeight: 200, overflowY: 'auto', boxShadow: '0 6px 16px rgba(15,23,42,0.12)', marginTop: 4
                  }}>
                    {BANKS.filter((b) => b.toLowerCase().includes(bankName.trim().toLowerCase())).map((b) => (
                      <div
                        key={b}
                        onMouseDown={() => { setBankName(b); setShowBankDropdown(false); }}
                        style={{ padding: '9px 12px', cursor: 'pointer', fontSize: 14, borderBottom: '1px solid #f1f5f9' }}
                        onMouseEnter={(e) => { e.currentTarget.style.background = '#eff6ff'; }}
                        onMouseLeave={(e) => { e.currentTarget.style.background = '#fff'; }}
                      >
                        {b}
                      </div>
                    ))}
                    {BANKS.filter((b) => b.toLowerCase().includes(bankName.trim().toLowerCase())).length === 0 && (
                      <div style={{ padding: '9px 12px', fontSize: 13, color: '#64748b' }}>Không tìm thấy ngân hàng phù hợp</div>
                    )}
                  </div>
                )}
              </div>

              <label>Số tài khoản người nhận</label>
              <div style={{ display: 'flex', gap: 8, marginBottom: 10 }}>
                <input value={toAccountNumber} onChange={(e) => setToAccountNumber(e.target.value)} style={{ margin: 0 }} required />
                <button type="button" className="btn btn-secondary" onClick={verifyRecipient} style={{ whiteSpace: 'nowrap' }}>Kiểm tra</button>
              </div>

              {recipientName && (
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', background: '#f0fdf4', border: '1px solid #bbf7d0', borderRadius: 8, padding: '8px 12px', marginBottom: 14 }}>
                  <span style={{ color: '#15803d', fontWeight: 600 }}>{recipientName}</span>
                  <button type="button" className="btn btn-outline" style={{ padding: '4px 10px', fontSize: 12 }} onClick={handleSaveBeneficiary}>
                    + Lưu người nhận
                  </button>
                </div>
              )}

              <label>Số tiền (VND)</label>
              <input type="number" min="1000" value={amount} onChange={(e) => setAmount(e.target.value)} required />
              <div className="chip-row">
                {QUICK_AMOUNTS.map((val) => (
                  <button type="button" key={val} className="chip" onClick={() => setAmount(String(val))}>
                    {val.toLocaleString('vi-VN')}đ
                  </button>
                ))}
              </div>

              <label>Nội dung chuyển tiền</label>
              <input value={description} onChange={(e) => setDescription(e.target.value)} />

              {msg && <div className="msg-ok">{msg}</div>}
              {err && <div className="msg-err">{err}</div>}
              <button className="btn" type="submit" style={{ width: '100%', padding: 12 }}>Chuyển tiền ngay</button>
            </form>
          </div>

          <div className="card">
            <h3>Danh bạ người nhận</h3>
            {beneficiaries.length === 0 ? (
              <p style={{ color: '#64748b', fontSize: 14 }}>Chưa có người nhận nào được lưu.</p>
            ) : (
              beneficiaries.map((b) => (
                <div
                  key={b.id}
                  className="beneficiary-item"
                  onClick={() => { setBankName(b.bankName); setToAccountNumber(b.accountNumber); setRecipientName(b.accountHolderName); }}
                >
                  <div>
                    <div style={{ fontWeight: 700, color: '#0b2545' }}>{b.accountHolderName}</div>
                    <div style={{ fontSize: 13, color: '#64748b' }}>{b.bankName} • {b.accountNumber}</div>
                  </div>
                  <button type="button" className="btn btn-danger" style={{ padding: '4px 9px', fontSize: 12 }} onClick={(e) => handleDeleteBeneficiary(b.id, e)}>
                    Xóa
                  </button>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {tab === 'topup' && (
        <div className="card" style={{ maxWidth: 520 }}>
          <h3>Nạp tiền vào tài khoản</h3>
          <form onSubmit={handleTopUp}>
            <label>Tài khoản thụ hưởng</label>
            <select value={fromAccountId} onChange={(e) => setFromAccountId(e.target.value)}>
              {accounts.map((a) => (
                <option key={a.id} value={a.id}>{a.accountNumber} — {Number(a.balance).toLocaleString('vi-VN')} VND</option>
              ))}
            </select>
            <label>Số tiền muốn nạp (VND)</label>
            <input type="number" min="10000" value={topUpAmount} onChange={(e) => setTopUpAmount(e.target.value)} required />
            <label>Ghi chú</label>
            <input value={topUpNote} onChange={(e) => setTopUpNote(e.target.value)} />
            {msg && <div className="msg-ok">{msg}</div>}
            {err && <div className="msg-err">{err}</div>}
            <button className="btn" type="submit">Gửi yêu cầu</button>
          </form>
        </div>
      )}

      {tab === 'history' && (
        <div className="card">
          <h3>Lịch sử giao dịch</h3>
          {history.length === 0 ? <p style={{ color: '#64748b' }}>Chưa có giao dịch nào.</p> : (
            <table>
              <thead>
                <tr><th>Mã GD</th><th>Loại</th><th>Số tiền</th><th>Nội dung</th><th>Trạng thái</th><th>Thời gian</th></tr>
              </thead>
              <tbody>
                {history.map((tx) => (
                  <tr key={tx.id}>
                    <td><b>{tx.transactionCode}</b></td>
                    <td>{tx.type}</td>
                    <td>{Number(tx.amount).toLocaleString('vi-VN')} VND</td>
                    <td>{tx.description}</td>
                    <td><span className="badge badge-ok">{tx.status}</span></td>
                    <td>{tx.createdAt?.replace('T', ' ').slice(0, 19)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </div>
  );
}
