import { NavLink, Outlet } from "react-router-dom";

export default function AdminLayout() {
  return (
    <div className="app-shell">
      <header className="site-header admin-header">
        <NavLink className="brand" to="/admin">
          <span className="brand-mark">AD</span>
          <span>
            <strong>Khu vực quản trị</strong>
            <small>Quản lý khách hàng và đơn giao</small>
          </span>
        </NavLink>
        <nav className="main-nav" aria-label="Điều hướng quản trị">
          <NavLink to="/admin" end>Tổng quan</NavLink>
          <NavLink to="/admin/customers">Khách hàng</NavLink>
          <NavLink to="/admin/deliveries">Đơn giao hàng</NavLink>
          <NavLink to="/admin/drivers">Tài xế</NavLink>
          <NavLink to="/admin/assignments">Phân công</NavLink>
          <NavLink to="/admin/payments">Thanh toán</NavLink>
          <NavLink to="/admin/employees">Nhân viên</NavLink>
          <NavLink to="/">Giao diện khách</NavLink>
        </nav>
      </header>
      <main className="page-container">
        <Outlet />
      </main>
      <footer className="site-footer">Quản trị chỉ phục vụ bài thực hành, chưa có xác thực/phân quyền.</footer>
    </div>
  );
}
