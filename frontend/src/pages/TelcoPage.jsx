import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function TelcoPage() {
  const [accounts, setAccounts] = useState([]);
  const [packages, setPackages] = useState([]);
  const [vouchers, setVouchers] = useState([]);
  const [accountId, setAccountId] = useState('');
  const [packageId, setPackageId] = useState('');
  const [targetPhone, setTargetPhone] = useState('0987654321');
  const [userPromotionId, setUserPromotionId] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    axiosClient.get('/accounts/me').then((r) => { setAccounts(r.data); if (r.data[0]) setAccountId(r.data[0].id); });
    axiosClient.get('/telco/packages').then((r) => { setPackages(r.data); if (r.data[0]) setPackageId(r.data[0].id); });
    axiosClient.get('/promotions/me').then((r) => setVouchers(r.data.filter((v) => v.status === 'AVAILABLE')));
  }, []);

  const handlePay = async (e) => {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      const { data } = await axiosClient.post('/telco/orders', {
        accountId: Number(accountId),
        packageId: Number(packageId),
        targetPhone,
        userPromotionId: userPromotionId ? Number(userPromotionId) : null
      }, { headers: { 'Idempotency-Key': crypto.randomUUID() } });
      setMsg(`Thanh toán thành công! Mã đơn: ${data.orderCode} - Thực trả: ${Number(data.finalAmount).toLocaleString('vi-VN')} VND`);
    } catch (e) {
      setErr(e.response?.data?.error || 'Thanh toán thất bại');
    }
  };

  return (
    <div className="container">
      <div className="card">
        <h3>Nạp điện thoại / Data 4G (Áp dụng Voucher)</h3>
        <form onSubmit={handlePay}>
          <label>Tài khoản thanh toán</label>
          <select value={accountId} onChange={(e) => setAccountId(e.target.value)}>
            {accounts.map((a) => <option key={a.id} value={a.id}>{a.accountNumber} ({Number(a.balance).toLocaleString('vi-VN')} VND)</option>)}
          </select>

          <label>Số điện thoại</label>
          <input value={targetPhone} onChange={(e) => setTargetPhone(e.target.value)} required />

          <label>Chọn gói dịch vụ</label>
          <select value={packageId} onChange={(e) => setPackageId(e.target.value)}>
            {packages.map((p) => <option key={p.id} value={p.id}>{p.provider.providerName} - {p.packageName} ({Number(p.price).toLocaleString('vi-VN')} VND)</option>)}
          </select>

          <label>Áp dụng Voucher (tùy chọn)</label>
          <select value={userPromotionId} onChange={(e) => setUserPromotionId(e.target.value)}>
            <option value="">-- Không sử dụng Voucher --</option>
            {vouchers.map((v) => <option key={v.id} value={v.id}>{v.promotion.promoCode} - {v.promotion.title}</option>)}
          </select>

          {msg && <div className="msg-ok">{msg}</div>}
          {err && <div className="msg-err">{err}</div>}
          <button className="btn" type="submit">Xác nhận thanh toán</button>
        </form>
      </div>
    </div>
  );
}
