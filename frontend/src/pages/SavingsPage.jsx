import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function SavingsPage() {
  const [products, setProducts] = useState([]);
  const [mySavings, setMySavings] = useState([]);

  useEffect(() => {
    axiosClient.get('/savings/products').then((r) => setProducts(r.data));
    axiosClient.get('/savings/accounts/me').then((r) => setMySavings(r.data));
  }, []);

  return (
    <div>
      <div className="card">
        <h3>Danh sách sổ tiết kiệm của tôi</h3>
        {mySavings.length === 0 ? <p style={{ color: '#64748b' }}>Hiện chưa có sổ tiết kiệm nào.</p> : (
          <table>
            <thead>
              <tr><th>Mã sổ</th><th>Tiền gốc</th><th>Lãi suất</th><th>Lãi dự kiến</th><th>Ngày mở</th><th>Đáo hạn</th><th>Trạng thái</th></tr>
            </thead>
            <tbody>
              {mySavings.map((s) => (
                <tr key={s.id}>
                  <td><b>{s.savingsCode}</b></td>
                  <td>{Number(s.principalAmount).toLocaleString('vi-VN')} VND</td>
                  <td>{s.interestRate}% ({s.termMonths}T)</td>
                  <td>{Number(s.estimatedInterest).toLocaleString('vi-VN')} VND</td>
                  <td>{s.openDate}</td>
                  <td>{s.maturityDate}</td>
                  <td><span className={`badge ${s.status === 'ACTIVE' ? 'badge-ok' : ''}`}>{s.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <div className="card">
        <h3>Biểu lãi suất tiết kiệm</h3>
        <table>
          <thead><tr><th>Mã gói</th><th>Sản phẩm</th><th>Kỳ hạn</th><th>Lãi suất</th><th>Tối thiểu</th></tr></thead>
          <tbody>
            {products.map((p) => (
              <tr key={p.id}>
                <td><b>{p.productCode}</b></td>
                <td>{p.productName}</td>
                <td>{p.termMonths} tháng</td>
                <td><b>{p.interestRate}%/năm</b></td>
                <td>{Number(p.minAmount).toLocaleString('vi-VN')} VND</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
