import { useEffect, useState } from "react";
import { getApiError } from "../../services/api.js";
import { customerService } from "../../services/customerService.js";
import { deliveryService } from "../../services/deliveryService.js";

const blankDelivery = { customerId: "", pickupAddress: "", deliveryAddress: "", weight: "1" };
const statuses = ["PENDING", "ASSIGNMENT_PENDING", "ASSIGNED", "PICKED_UP", "IN_TRANSIT", "DELIVERED", "CANCELLED", "FAILED"];

export default function DeliveryAdminPage() {
  const [deliveries, setDeliveries] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [form, setForm] = useState(blankDelivery);
  const [editingId, setEditingId] = useState(null);
  const [statusChoices, setStatusChoices] = useState({});
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [isError, setIsError] = useState(false);

  async function loadData() {
    setLoading(true);
    try {
      const [deliveryData, customerData] = await Promise.all([
        deliveryService.getAll(),
        customerService.getAll(),
      ]);
      setDeliveries(deliveryData);
      setCustomers(customerData);
      setForm((current) => ({
        ...current,
        customerId: current.customerId || (customerData[0] ? String(customerData[0].id) : ""),
      }));
      setMessage("");
      setIsError(false);
      return true;
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
      return false;
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  function resetForm() {
    setForm({ ...blankDelivery, customerId: customers[0] ? String(customers[0].id) : "" });
    setEditingId(null);
  }

  async function saveDelivery(event) {
    event.preventDefault();
    setSaving(true);
    setMessage("");
    setIsError(false);
    const payload = {
      ...form,
      customerId: Number(form.customerId),
      weight: Number(form.weight),
    };
    try {
      const successMessage = editingId === null
        ? "Đã tạo đơn giao hàng; khách hàng được xác minh qua Customer Service."
        : "Đã cập nhật đơn giao hàng.";
      if (editingId === null) {
        await deliveryService.create(payload);
      } else {
        await deliveryService.update(editingId, payload);
      }
      resetForm();
      if (await loadData()) setMessage(successMessage);
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    } finally {
      setSaving(false);
    }
  }

  function editDelivery(delivery) {
    setEditingId(delivery.id);
    setForm({
      customerId: String(delivery.customerId),
      pickupAddress: delivery.pickupAddress,
      deliveryAddress: delivery.deliveryAddress,
      weight: String(delivery.weight),
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function deleteDelivery(delivery) {
    if (!window.confirm(`Xóa đơn ${delivery.trackingCode}?`)) return;
    try {
      await deliveryService.remove(delivery.id);
      if (await loadData()) setMessage("Đã xóa đơn giao hàng.");
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    }
  }

  async function saveStatus(delivery) {
    try {
      const nextStatus = statusChoices[delivery.id] || delivery.status;
      await deliveryService.updateStatus(delivery.id, nextStatus);
      if (await loadData()) setMessage(`Đã cập nhật ${delivery.trackingCode} thành ${nextStatus}.`);
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    }
  }

  return (
    <section>
      <p className="eyebrow">ADMIN · DELIVERY SERVICE</p>
      <h1>Quản lý đơn giao hàng</h1>
      <div className="admin-grid">
        <form className="panel form-panel" onSubmit={saveDelivery}>
          <div className="panel-heading">
            <h2>{editingId === null ? "Tạo đơn" : `Sửa đơn #${editingId}`}</h2>
            {editingId !== null ? <button className="button subtle" type="button" onClick={resetForm}>Hủy sửa</button> : null}
          </div>
          <label>Khách hàng
            <select value={form.customerId} onChange={(event) => setForm({ ...form, customerId: event.target.value })} required disabled={!customers.length}>
              {customers.map((customer) => <option key={customer.id} value={customer.id}>{customer.name} · #{customer.id}</option>)}
            </select>
          </label>
          <label>Địa chỉ lấy hàng<input value={form.pickupAddress} maxLength="500" onChange={(event) => setForm({ ...form, pickupAddress: event.target.value })} required /></label>
          <label>Địa chỉ giao hàng<input value={form.deliveryAddress} maxLength="500" onChange={(event) => setForm({ ...form, deliveryAddress: event.target.value })} required /></label>
          <label>Khối lượng (kg)<input type="number" min="0.01" max="999999.99" step="0.01" value={form.weight} onChange={(event) => setForm({ ...form, weight: event.target.value })} required /></label>
          {message ? <p className={`notice ${isError ? "error" : "success"}`} role="status">{message}</p> : null}
          <button className="button primary full-width" disabled={saving || !customers.length}>{saving ? "Đang lưu…" : "Lưu đơn giao hàng"}</button>
          {!customers.length ? <p className="muted">Cần tạo khách hàng trước khi tạo đơn.</p> : null}
        </form>
        <div className="panel table-panel">
          <div className="panel-heading"><h2>Danh sách đơn</h2><span className="status-pill">{deliveries.length} đơn</span></div>
          {loading ? <p className="muted">Đang tải dữ liệu…</p> : null}
          {!loading && deliveries.length === 0 ? <p className="empty-state">Chưa có đơn giao hàng.</p> : null}
          <div className="table-scroll">
            <table>
              <thead><tr><th>Vận đơn</th><th>Khách</th><th>Hành trình</th><th>Phí / trạng thái</th><th>Thao tác</th></tr></thead>
              <tbody>
                {deliveries.map((delivery) => {
                  const pending = delivery.status === "PENDING";
                  return (
                    <tr key={delivery.id}>
                      <td><strong>{delivery.trackingCode}</strong><small>{new Date(delivery.createdAt).toLocaleDateString("vi-VN")}</small></td>
                      <td>#{delivery.customerId}<small>{delivery.weight} kg</small></td>
                      <td>{delivery.pickupAddress}<small>→ {delivery.deliveryAddress}</small></td>
                      <td>{Number(delivery.fee).toLocaleString("vi-VN")} ₫
                        <select className="status-select" value={statusChoices[delivery.id] || delivery.status}
                          onChange={(event) => setStatusChoices({ ...statusChoices, [delivery.id]: event.target.value })}>
                          {statuses.map((status) => <option key={status}>{status}</option>)}
                        </select>
                        <button className="button small secondary" onClick={() => saveStatus(delivery)}>Cập nhật trạng thái</button>
                      </td>
                      <td className="table-actions">
                        {pending ? <button className="button small secondary" onClick={() => editDelivery(delivery)}>Sửa</button> : null}
                        {pending ? <button className="button small danger" onClick={() => deleteDelivery(delivery)}>Xóa</button> : <span className="muted">Đã khóa</span>}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </section>
  );
}
