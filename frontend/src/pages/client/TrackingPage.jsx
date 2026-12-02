import { useState } from "react";
import { deliveryService } from "../../services/deliveryService.js";
import { getApiError } from "../../services/api.js";

export default function TrackingPage() {
  const [code, setCode] = useState("");
  const [delivery, setDelivery] = useState(null);
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setLoading(true);
    setMessage("");
    setDelivery(null);
    try {
      setDelivery(await deliveryService.track(code.trim()));
    } catch (error) {
      setMessage(getApiError(error));
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="content-narrow">
      <p className="eyebrow">TRA CỨU ĐƠN HÀNG</p>
      <h1>Theo dõi hành trình kiện hàng</h1>
      <p className="lead">Nhập mã vận đơn được cấp sau khi tạo đơn.</p>
      <form className="panel search-form" onSubmit={submit}>
        <label>
          Mã vận đơn
          <input value={code} onChange={(event) => setCode(event.target.value)}
            placeholder="Ví dụ: DLV..." required />
        </label>
        <button className="button primary" disabled={loading}>
          {loading ? "Đang tìm…" : "Tra cứu"}
        </button>
      </form>
      {message ? <p className="notice error" role="status">{message}</p> : null}
      {delivery ? (
        <article className="panel tracking-card">
          <div className="panel-heading">
            <div><p className="eyebrow">MÃ VẬN ĐƠN</p><h2>{delivery.trackingCode}</h2></div>
            <span className="status-pill">{delivery.status}</span>
          </div>
          <dl className="details-grid">
            <div><dt>Khách hàng</dt><dd>#{delivery.customerId}</dd></div>
            <div><dt>Khối lượng</dt><dd>{delivery.weight} kg</dd></div>
            <div><dt>Phí giao hàng</dt><dd>{Number(delivery.fee).toLocaleString("vi-VN")} ₫</dd></div>
            <div><dt>Ngày tạo</dt><dd>{new Date(delivery.createdAt).toLocaleString("vi-VN")}</dd></div>
            <div><dt>Nơi lấy hàng</dt><dd>{delivery.pickupAddress}</dd></div>
            <div><dt>Nơi giao hàng</dt><dd>{delivery.deliveryAddress}</dd></div>
          </dl>
          <h3>Lịch sử trạng thái</h3>
          <ol className="timeline">
            {(delivery.history || []).map((event, index) => (
              <li key={`${event.createdAt}-${index}`}>
                <strong>{event.status}</strong>
                <span>{event.note || "Cập nhật trạng thái"}</span>
                <time>{new Date(event.createdAt).toLocaleString("vi-VN")}</time>
              </li>
            ))}
          </ol>
        </article>
      ) : null}
    </section>
  );
}
