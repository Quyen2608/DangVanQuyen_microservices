import { useEffect, useState } from "react";
import { getApiError } from "../../services/api.js";
import { customerService } from "../../services/customerService.js";

const blankCustomer = { name: "", phone: "", email: "", address: "" };

export default function CustomerAdminPage() {
  const [customers, setCustomers] = useState([]);
  const [form, setForm] = useState(blankCustomer);
  const [editingId, setEditingId] = useState(null);
  const [query, setQuery] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [isError, setIsError] = useState(false);

  async function loadCustomers(filter = "") {
    setLoading(true);
    try {
      setCustomers(await customerService.getAll(filter));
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
    loadCustomers();
  }, []);

  function resetForm() {
    setForm(blankCustomer);
    setEditingId(null);
  }

  async function saveCustomer(event) {
    event.preventDefault();
    setSaving(true);
    setMessage("");
    setIsError(false);
    try {
      const successMessage = editingId === null ? "Đã thêm khách hàng." : "Đã cập nhật khách hàng.";
      if (editingId === null) {
        await customerService.create(form);
      } else {
        await customerService.update(editingId, form);
      }
      resetForm();
      if (await loadCustomers(query)) setMessage(successMessage);
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    } finally {
      setSaving(false);
    }
  }

  async function deleteCustomer(customer) {
    if (!window.confirm(`Xóa khách hàng ${customer.name}?`)) return;
    try {
      await customerService.remove(customer.id);
      if (await loadCustomers(query)) setMessage("Đã xóa khách hàng.");
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    }
  }

  function editCustomer(customer) {
    setEditingId(customer.id);
    setForm({
      name: customer.name,
      phone: customer.phone,
      email: customer.email,
      address: customer.address,
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  return (
    <section>
      <p className="eyebrow">ADMIN · CUSTOMER SERVICE</p>
      <h1>Quản lý khách hàng</h1>
      <div className="admin-grid">
        <form className="panel form-panel" onSubmit={saveCustomer}>
          <div className="panel-heading">
            <h2>{editingId === null ? "Thêm khách hàng" : `Sửa khách #${editingId}`}</h2>
            {editingId !== null ? <button className="button subtle" type="button" onClick={resetForm}>Hủy sửa</button> : null}
          </div>
          <label>Tên khách hàng<input value={form.name} maxLength="120" onChange={(event) => setForm({ ...form, name: event.target.value })} required /></label>
          <label>Số điện thoại<input value={form.phone} maxLength="30" onChange={(event) => setForm({ ...form, phone: event.target.value })} required /></label>
          <label>Email<input type="email" value={form.email} maxLength="160" onChange={(event) => setForm({ ...form, email: event.target.value })} required /></label>
          <label>Địa chỉ<input value={form.address} maxLength="500" onChange={(event) => setForm({ ...form, address: event.target.value })} required /></label>
          <button className="button primary full-width" disabled={saving}>{saving ? "Đang lưu…" : "Lưu khách hàng"}</button>
        </form>
        <div className="panel table-panel">
          <div className="panel-heading"><h2>Danh sách</h2><span className="status-pill">{customers.length} khách</span></div>
          <form className="inline-search" onSubmit={(event) => { event.preventDefault(); loadCustomers(query); }}>
            <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Tìm tên, email, số điện thoại" />
            <button className="button secondary">Tìm</button>
          </form>
          {message ? <p className={`notice ${isError ? "error" : "success"}`} role="status">{message}</p> : null}
          {loading ? <p className="muted">Đang tải dữ liệu…</p> : null}
          {!loading && customers.length === 0 ? <p className="empty-state">Chưa có khách hàng.</p> : null}
          <div className="table-scroll">
            <table>
              <thead><tr><th>Khách hàng</th><th>Liên hệ</th><th>Địa chỉ</th><th>Thao tác</th></tr></thead>
              <tbody>
                {customers.map((customer) => (
                  <tr key={customer.id}>
                    <td><strong>{customer.name}</strong><small>#{customer.id}</small></td>
                    <td>{customer.email}<small>{customer.phone}</small></td>
                    <td>{customer.address}</td>
                    <td className="table-actions">
                      <button className="button small secondary" onClick={() => editCustomer(customer)}>Sửa</button>
                      <button className="button small danger" onClick={() => deleteCustomer(customer)}>Xóa</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </section>
  );
}
