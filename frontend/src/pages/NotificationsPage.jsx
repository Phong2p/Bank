import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function NotificationsPage() {
  const [items, setItems] = useState([]);

  const load = () => axiosClient.get('/notifications/me').then((r) => setItems(r.data));
  useEffect(() => { load(); }, []);

  const markRead = async (id) => {
    await axiosClient.put(`/notifications/${id}/read`);
    load();
  };

  return (
    <div className="card">
      <h3>Thông báo biến động số dư & hệ thống</h3>
      {items.length === 0 ? <p>Chưa có thông báo nào.</p> : (
        <table>
          <thead><tr><th>Tiêu đề</th><th>Nội dung</th><th>Thời gian</th><th>Trạng thái</th></tr></thead>
          <tbody>
            {items.map((n) => (
              <tr key={n.id} style={{ background: n.read ? '#fff' : '#eff6ff' }}>
                <td><b>{n.title}</b></td>
                <td>{n.message}</td>
                <td>{n.createdAt?.replace('T', ' ').slice(0, 19)}</td>
                <td>
                  {n.read ? <span className="badge">Đã đọc</span> : (
                    <button className="btn" onClick={() => markRead(n.id)}>Đánh dấu đã đọc</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
