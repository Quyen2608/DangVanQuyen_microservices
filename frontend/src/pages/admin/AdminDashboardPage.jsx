import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getApiError } from "../../services/api.js";
import { customerService } from "../../services/customerService.js";
import { deliveryService } from "../../services/deliveryService.js";

export default function AdminDashboardPage() {
  const [summary, setSummary] = useState({ customers: 0, deliveries: 0, pending: 0 });
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([customerService.getAll(), deliveryService.getAll()])
      .then(([customers, deliveries]) => {
        setSummary({
          customers: customers.length,
          deliveries: deliveries.length,
          pending: deliveries.filter((delivery) => delivery.status === "PENDING").length,
        });
      })
      .catch((reason) => setError(getApiError(reason)));
  }, []);

  return (
    <section>
      <p className="eyebrow">BẢNG ĐIỀU KHIỂN</p>
      <h1>Tổng quan hệ thống</h1>
      <p className="lead">Dữ liệu được tải trực tiếp từ Customer Service và Delivery Service.</p>
      {error ? <p className="notice error" role="alert">{error}</p> : null}
      <div className="stat-grid">
        <article className="stat-card"><span>Khách hàng</span><strong>{summary.customers}</strong><Link to="/admin/customers">Quản lý khách →</Link></article>
        <article className="stat-card"><span>Đơn giao</span><strong>{summary.deliveries}</strong><Link to="/admin/deliveries">Quản lý đơn →</Link></article>
        <article className="stat-card"><span>Chờ xử lý</span><strong>{summary.pending}</strong><Link to="/admin/deliveries">Cập nhật trạng thái →</Link></article>
      </div>
      <div className="panel info-panel">
        <h2>Quy trình liên Microservices</h2>
        <p>Khi tạo hoặc cập nhật đơn, Delivery Service gọi Customer Service qua RestClient để xác minh mã khách hàng. Không truy cập trực tiếp database của service khác.</p>
      </div>
    </section>
  );
}
