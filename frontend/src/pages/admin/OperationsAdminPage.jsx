import { useEffect, useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import { getApiError } from "../../services/api.js";
import {
  assignmentService,
  driverService,
  employeeService,
  paymentService,
} from "../../services/operationsService.js";

const definitions = {
  drivers: {
    title: "Tài xế",
    service: driverService,
    columns: ["name", "phone", "licenseNumber", "vehiclePlate", "available", "active"],
    fields: [
      { name: "name", label: "Họ tên", required: true },
      { name: "phone", label: "Số điện thoại", required: true },
      { name: "licenseNumber", label: "Số giấy phép", required: true },
      { name: "vehicleType", label: "Loại phương tiện", required: true },
      { name: "vehiclePlate", label: "Biển số xe", required: true },
      { name: "zones", label: "Khu vực (phân cách bằng dấu phẩy)", required: true },
      { name: "active", label: "Đang hoạt động", type: "checkbox" },
    ],
    blank: { name: "", phone: "", licenseNumber: "", vehicleType: "", vehiclePlate: "", zones: "", active: true },
  },
  assignments: {
    title: "Phân công",
    service: assignmentService,
    columns: ["deliveryId", "driverId", "status", "assignedAt"],
    fields: [
      { name: "deliveryId", label: "Mã đơn giao hàng", type: "number", required: true },
      { name: "driverId", label: "Mã tài xế", type: "number", required: true },
    ],
    blank: { deliveryId: "", driverId: "" },
  },
  payments: {
    title: "Thanh toán / COD",
    service: paymentService,
    columns: ["deliveryId", "customerId", "amount", "method", "status"],
    fields: [
      { name: "deliveryId", label: "Mã đơn giao hàng", type: "number", required: true },
      { name: "amount", label: "Số tiền (₫)", type: "number", min: "0.01", step: "0.01", required: true },
      { name: "method", label: "Phương thức", type: "select", options: ["COD", "ONLINE"] },
    ],
    blank: { deliveryId: "", amount: "", method: "COD" },
  },
  employees: {
    title: "Nhân viên",
    service: employeeService,
    columns: ["name", "email", "phone", "role", "active"],
    fields: [
      { name: "name", label: "Họ tên", required: true },
      { name: "email", label: "Email", type: "email", required: true },
      { name: "phone", label: "Số điện thoại", required: true },
      { name: "role", label: "Vai trò", type: "select", options: ["STAFF", "ADMIN"] },
      { name: "active", label: "Đang hoạt động", type: "checkbox" },
      { name: "password", label: "Mật khẩu (bỏ trống khi không đổi)", type: "password" },
    ],
    blank: { name: "", email: "", phone: "", role: "STAFF", active: true, password: "" },
  },
};

function toPayload(resource, form, editing) {
  const payload = { ...form };
  if (resource === "drivers") {
    payload.zones = form.zones.split(",").map((zone) => zone.trim()).filter(Boolean);
  }
  if (resource === "assignments") {
    payload.deliveryId = Number(form.deliveryId);
    payload.driverId = Number(form.driverId);
  }
  if (resource === "payments") {
    payload.deliveryId = Number(form.deliveryId);
    payload.amount = Number(form.amount);
  }
  if (resource === "employees" && editing && !payload.password) delete payload.password;
  return payload;
}

export default function OperationsAdminPage() {
  const { resource } = useParams();
  const config = definitions[resource];
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState(config?.blank || {});
  const [editingId, setEditingId] = useState(null);
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [isError, setIsError] = useState(false);
  const heading = useMemo(() => config?.title || "Không tìm thấy chức năng", [config]);

  async function loadRows() {
    if (!config) return;
    setLoading(true);
    try {
      setRows(await config.service.getAll());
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
    setForm(config?.blank || {});
    setEditingId(null);
    loadRows();
  }, [resource]);

  if (!config) {
    return <section><h1>{heading}</h1><p className="notice error">Hãy chọn một mục trong thanh quản trị.</p></section>;
  }

  function reset() {
    setForm(config.blank);
    setEditingId(null);
  }

  async function save(event) {
    event.preventDefault();
    try {
      const payload = toPayload(resource, form, editingId !== null);
      if (editingId === null) {
        await config.service.create(payload);
      } else {
        await config.service.update(editingId, payload);
      }
      const successMessage = editingId === null ? "Đã tạo dữ liệu." : "Đã cập nhật dữ liệu.";
      reset();
      if (await loadRows()) setMessage(successMessage);
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    }
  }

  function startEdit(row) {
    setEditingId(row.id);
    setForm({
      ...config.blank,
      ...row,
      zones: Array.isArray(row.zones) ? row.zones.join(", ") : "",
      password: "",
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function remove(row) {
    if (!window.confirm(`Xóa bản ghi #${row.id}?`)) return;
    try {
      await config.service.remove(row.id);
      if (await loadRows()) setMessage("Đã xóa dữ liệu.");
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    }
  }

  async function runAction(row, action) {
    try {
      if (resource === "drivers") {
        await driverService.setAvailability(row.id, !row.available);
      } else if (resource === "assignments") {
        await assignmentService.recordResult(row.id, action);
      } else if (resource === "payments") {
        if (action === "simulate") await paymentService.simulateOnline(row.id);
        if (action === "reconcile") await paymentService.reconcileCod(row.id);
        if (action === "refund") await paymentService.refund(row.id);
      }
      await loadRows();
      setMessage("Đã cập nhật trạng thái.");
      setIsError(false);
    } catch (error) {
      setMessage(getApiError(error));
      setIsError(true);
    }
  }

  return (
    <section>
      <p className="eyebrow">ADMIN · {resource.toUpperCase()} SERVICE</p>
      <h1>Quản lý {heading.toLowerCase()}</h1>
      <div className="admin-grid">
        <form className="panel form-panel" onSubmit={save}>
          <div className="panel-heading">
            <h2>{editingId === null ? `Thêm ${heading.toLowerCase()}` : `Sửa bản ghi #${editingId}`}</h2>
            {editingId !== null ? <button className="button subtle" type="button" onClick={reset}>Hủy sửa</button> : null}
          </div>
          {config.fields.map((field) => (
            <label key={field.name} className={field.type === "checkbox" ? "checkbox-field" : ""}>
              {field.type === "checkbox" ? (
                <>
                  <input type="checkbox" checked={Boolean(form[field.name])}
                    onChange={(event) => setForm({ ...form, [field.name]: event.target.checked })} />
                  {field.label}
                </>
              ) : field.type === "select" ? (
                <>
                  {field.label}
                  <select value={form[field.name]} onChange={(event) => setForm({ ...form, [field.name]: event.target.value })}>
                    {field.options.map((option) => <option key={option}>{option}</option>)}
                  </select>
                </>
              ) : (
                <>
                  {field.label}
                  <input type={field.type || "text"} value={form[field.name] ?? ""}
                    min={field.min} step={field.step}                     required={field.required || (resource === "employees" && field.name === "password" && editingId === null)}
                    onChange={(event) => setForm({ ...form, [field.name]: event.target.value })} />
                </>
              )}
            </label>
          ))}
          {message ? <p className={`notice ${isError ? "error" : "success"}`} role="status">{message}</p> : null}
          <button className="button primary full-width">Lưu</button>
        </form>

        <div className="panel table-panel">
          <div className="panel-heading"><h2>Danh sách</h2><span className="status-pill">{rows.length} bản ghi</span></div>
          {loading ? <p className="muted">Đang tải dữ liệu…</p> : null}
          {!loading && rows.length === 0 ? <p className="empty-state">Chưa có dữ liệu.</p> : null}
          <div className="table-scroll">
            <table>
              <thead><tr>{config.columns.map((column) => <th key={column}>{column}</th>)}<th>Thao tác</th></tr></thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.id}>
                    {config.columns.map((column) => (
                      <td key={column}>{typeof row[column] === "boolean" ? (row[column] ? "Có" : "Không") : String(row[column] ?? "—")}</td>
                    ))}
                    <td className="table-actions">
                      <button className="button small secondary" onClick={() => startEdit(row)}>Sửa</button>
                      <button className="button small danger" onClick={() => remove(row)}>Xóa</button>
                      {resource === "drivers" ? (
                        <button className="button small secondary" onClick={() => runAction(row, "availability")}>
                          {row.available ? "Bận" : "Sẵn sàng"}
                        </button>
                      ) : null}
                      {resource === "assignments" && row.status === "ASSIGNED" ? (
                        <>
                          <button className="button small primary" onClick={() => runAction(row, "DELIVERED")}>Đã giao</button>
                          <button className="button small danger" onClick={() => runAction(row, "FAILED")}>Thất bại</button>
                        </>
                      ) : null}
                      {resource === "payments" ? (
                        <>
                          {row.method === "ONLINE" && row.status === "PENDING" ? <button className="button small primary" onClick={() => runAction(row, "simulate")}>Mô phỏng thanh toán</button> : null}
                          {row.method === "COD" && row.status === "COD_PENDING" ? <button className="button small primary" onClick={() => runAction(row, "reconcile")}>Đối soát COD</button> : null}
                          {row.status === "PAID" ? <button className="button small danger" onClick={() => runAction(row, "refund")}>Hoàn tiền</button> : null}
                        </>
                      ) : null}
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
