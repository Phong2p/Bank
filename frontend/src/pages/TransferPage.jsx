import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function TransferPage() {
  const [accounts, setAccounts] = useState([]);
  const [fromAccountId, setFromAccountId] = useState('');
  const [toAccountNumber, setToAccountNumber] = useState('MB10000002');
  const [recipientName, setRecipientName] = useState('');
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('Chuyen tien noi bo');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    axiosClient.get('/accounts/me').then((res) => {
      setAccounts(res.data);
      if (res.data.length > 0) setFromAccountId(res.data[0].id);
    });
  }, []);

  const verifyRecipient = async () => {
    setErr(''); setRecipientName('');
    try {
      const { data } = await axiosClient.get(`/accounts/verify?accountNumber=${toAccountNumber}`);
      setRecipientName(data.fullName);
    } catch (e) {
      setErr(e.response?.data?.error || 'Không tìm thấy người nhận');
    }
  };

  const handleTransfer = async (e) => {
    e.preventDefault();
    setErr(''); setMsg('');
    try {
      const idempotencyKey = crypto.randomUUID();
      const { data } = await axiosClient.post('/transfers',
        { fromAccountId: Number(fromAccountId), toAccountNumber, amount: Number(amount), description },
        { headers: { 'Idempotency-Key': idempotencyKey } }
      );
      setMsg(`Chuyển tiền thành công! Mã GD: ${data.transactionCode}`);
      setAmount('');
    } catch (e) {
      setErr(e.response?.data?.error || 'Giao dịch thất bại');
    }
  };

  return (
    <div className="container">
      <div className="card">
        <h3>Chuyển tiền nội bộ (Internal Transfer)</h3>
        <form onSubmit={handleTransfer}>
          <label>Tài khoản nguồn</label>
          <select value={fromAccountId} onChange={(e) => setFromAccountId(e.target.value)}>
            {accounts.map((a) => (
              <option key={a.id} value={a.id}>{a.accountNumber} - Số dư: {Number(a.balance).toLocaleString('vi-VN')} VND</option>
            ))}
          </select>

          <label>Số tài khoản người nhận</label>
          <div style={{ display: 'flex', gap: 8 }}>
            <input value={toAccountNumber} onChange={(e) => setToAccountNumber(e.target.value)} required />
            <button type="button" className="btn btn-secondary" onClick={verifyRecipient} style={{ height: 38, marginTop: 6 }}>Kiểm tra</button>
          </div>
          {recipientName && <div className="msg-ok">Chủ tài khoản: {recipientName}</div>}

          <label>Số tiền (VND)</label>
          <input type="number" min="1000" value={amount} onChange={(e) => setAmount(e.target.value)} required />

          <label>Nội dung</label>
          <input value={description} onChange={(e) => setDescription(e.target.value)} />

          {msg && <div className="msg-ok">{msg}</div>}
          {err && <div className="msg-err">{err}</div>}
          <button className="btn" type="submit">Xác nhận chuyển tiền</button>
        </form>
      </div>
    </div>
  );
}
