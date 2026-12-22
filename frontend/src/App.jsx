import { useState } from 'react';
import { BrowserRouter, Routes, Route, NavLink, Link, Navigate } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import TransactionsPage from './pages/TransactionsPage';
import SavingsPage from './pages/SavingsPage';
import TelcoPage from './pages/TelcoPage';
import NotificationsPage from './pages/NotificationsPage';
import ProfilePage from './pages/ProfilePage';
import AdminDashboardPage from './pages/AdminDashboardPage';

function AppLayout({ user, onLogout, children }) {
  const initial = (user?.fullName || user?.username || 'U').charAt(0).toUpperCase();
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">MiniBank</div>
        <nav className="sidebar-nav">
          {user.role === 'CUSTOMER' ? (
            <>
              <NavLink to="/" end className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>🏠 Trang chủ</NavLink>
              <NavLink to="/transactions" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>💸 Giao dịch</NavLink>
              <NavLink to="/savings" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>🏦 Sổ tiết kiệm</NavLink>
              <NavLink to="/telco" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>📱 Nạp ĐT / 4G</NavLink>
              <NavLink to="/notifications" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>🔔 Thông báo</NavLink>
              <NavLink to="/profile" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>👤 Thông tin cá nhân</NavLink>
            </>
          ) : (
            <>
              <NavLink to="/admin" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>🛡️ Quản trị & Quầy GD</NavLink>
              <NavLink to="/profile" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>👤 Thông tin cá nhân</NavLink>
            </>
          )}
        </nav>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <span className="topbar-bank">Ngân Hàng Số MiniBank</span>
            <span className="topbar-greeting">Xin chào, <b>{user.fullName}</b></span>
          </div>
          <div className="topbar-right">
            <Link to="/profile" className="user-pill" title="Nhập mã PIN để xem & cài đặt thông tin cá nhân">
              <span className="avatar">{initial}</span>
              <span>{user.fullName}</span>
            </Link>
            <button className="btn btn-secondary" onClick={onLogout}>Đăng xuất</button>
          </div>
        </header>
        <main className="content">{children}</main>
      </div>
    </div>
  );
}

export default function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('user');
    return saved ? JSON.parse(saved) : null;
  });

  const logout = () => {
    localStorage.clear();
    setUser(null);
  };

  const protect = (element) => user ? <AppLayout user={user} onLogout={logout}>{element}</AppLayout> : <Navigate to="/login" />;

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage onLogin={setUser} />} />
        <Route path="/register" element={<RegisterPage onLogin={setUser} />} />
        <Route path="/" element={user?.role === 'ADMIN' ? <Navigate to="/admin" /> : protect(<DashboardPage />)} />
        <Route path="/transactions" element={user?.role === 'ADMIN' ? <Navigate to="/admin" /> : protect(<TransactionsPage />)} />
        <Route path="/savings" element={user?.role === 'ADMIN' ? <Navigate to="/admin" /> : protect(<SavingsPage />)} />
        <Route path="/telco" element={user?.role === 'ADMIN' ? <Navigate to="/admin" /> : protect(<TelcoPage />)} />
        <Route path="/notifications" element={user?.role === 'ADMIN' ? <Navigate to="/admin" /> : protect(<NotificationsPage />)} />
        <Route path="/profile" element={protect(<ProfilePage onUpdateUser={setUser} />)} />
        <Route path="/admin" element={user?.role === 'ADMIN' ? protect(<AdminDashboardPage />) : <Navigate to="/" />} />
      </Routes>
    </BrowserRouter>
  );
}
