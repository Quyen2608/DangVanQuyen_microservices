import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getApiError } from "../../services/api.js";
import { customerService } from "../../services/customerService.js";
import { deliveryService } from "../../services/deliveryService.js";

const emptyForm = {
  customerId: "",
  pickupAddress: "",
  deliveryAddress: "",
  weight: "1",
};

export default function ClientPage() {
  const [customers, setCustomers] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [created, setCreated] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);

  async function loadCustomers() {
    setLoading(true);
    try {
      const data = await customerService.getAll();
      setCustomers(data);
      setForm((current) => ({
        ...current,
        customerId: current.customerId || (data[0] ? String(data[0].id) : ""),
      }));
      setMessage("");
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCustomers();
  }, []);

  function updateField(event) {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  }

  async function submitDelivery(event) {
    event.preventDefault();
    setSubmitting(true);
    setMessage("");
    setIsError(false);
    setCreated(null);
    try {
      const result = await deliveryService.create({
        ...form,
        customerId: Number(form.customerId),
        weight: Number(form.weight),
      });
      setCreated(result);
      setForm((current) => ({ ...current, deliveryAddress: "", weight: "1" }));
      setMessage("Đã tạo đơn giao hàng thành công.");
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="hero-grid">
      <div className="hero-copy">
        <p className="eyebrow">GỬI HÀNG · THEO DÕI · HOÀN TẤT</p>
        <h1>Giao hàng dễ dàng, theo dõi rõ ràng.</h1>
        <p className="lead">
          Tạo đơn giao hàng. Delivery Service sẽ xác minh khách hàng với Customer
          Service trước khi lưu đơn.
        </p>
        <div className="hero-points">
          <span><b>01</b> Chọn khách hàng</span>
          <span><b>02</b> Nhập thông tin kiện hàng</span>
          <span><b>03</b> Nhận mã vận đơn</span>
        </div>
        <Link className="text-link" to="/track">Đã có mã vận đơn? Tra cứu ngay →</Link>
      </div>

      <form className="panel booking-form" onSubmit={submitDelivery}>
        <div className="panel-heading">
          <div>
            <p className="eyebrow">TẠO YÊU CẦU</p>
            <h2>Đặt giao hàng</h2>
          </div>
          <span className="status-pill">Kết nối 2 service</span>
        </div>
        {loading ? <p className="muted">Đang tải danh sách khách hàng…</p> : null}
        {!loading && customers.length === 0 ? (
          <div className="notice error">
            Chưa có khách hàng. Hãy tạo khách hàng trước tại <Link to="/admin/customers">Quản trị khách hàng</Link>.
          </div>
        ) : null}
        <label>
          Khách hàng
          <select
            name="customerId"
            value={form.customerId}
            onChange={updateField}
            required
            disabled={loading || customers.length === 0}
          >
            {customers.map((customer) => (
              <option key={customer.id} value={customer.id}>
                {customer.name} · {customer.phone}
              </option>
            ))}
          </select>
        </label>
        <label>
          Địa chỉ lấy hàng
          <input
            name="pickupAddress"
            value={form.pickupAddress}
            onChange={updateField}
            maxLength="500"
            placeholder="Số nhà, đường, quận/huyện"
            required
          />
        </label>
        <label>
          Địa chỉ giao hàng
          <input
            name="deliveryAddress"
            value={form.deliveryAddress}
            onChange={updateField}
            maxLength="500"
            placeholder="Số nhà, đường, quận/huyện"
            required
          />
        </label>
        <label>
          Khối lượng (kg)
          <input
            name="weight"
            type="number"
            min="0.01"
            max="999999.99"
            step="0.01"
            value={form.weight}
            onChange={updateField}
            required
          />
        </label>
        {message ? <p className={`notice ${isError ? "error" : "success"}`} role="status">{message}</p> : null}
        {created ? (
          <div className="success-card">
            <strong>Mã vận đơn: {created.trackingCode}</strong>
            <span>Phí dự kiến: {Number(created.fee).toLocaleString("vi-VN")} ₫</span>
            <Link to="/track">Theo dõi đơn hàng →</Link>
          </div>
        ) : null}
        <button className="button primary full-width" type="submit"
          disabled={submitting || loading || customers.length === 0}>
          {submitting ? "Đang tạo đơn…" : "Xác nhận giao hàng"}
        </button>
      </form>
    </section>
  );
}
