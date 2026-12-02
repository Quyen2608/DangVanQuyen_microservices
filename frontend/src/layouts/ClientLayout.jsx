import { Link, NavLink, Outlet } from "react-router-dom";

export default function ClientLayout() {
  return (
    <div className="app-shell">
      <header className="site-header">
        <Link className="brand" to="/">
          <span className="brand-mark">GH</span>
          <span>
            <strong>Giao Hàng Nhanh</strong>
            <small>Lab 03 · Microservices</small>
          </span>
        </Link>
        <nav className="main-nav" aria-label="Điều hướng khách hàng">
          <NavLink to="/" end>Đặt giao hàng</NavLink>
          <NavLink to="/track">Tra cứu vận đơn</NavLink>
          <NavLink to="/admin">Quản trị</NavLink>
        </nav>
      </header>
      <main className="page-container">
        <Outlet />
      </main>
      <footer className="site-footer">Customer Service · Delivery Service · REST APIs</footer>
    </div>
  );
}
