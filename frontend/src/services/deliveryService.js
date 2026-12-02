import { deliveryApi } from "./api.js";

export const deliveryService = {
  async getAll() {
    const response = await deliveryApi.get("/deliveries");
    return response.data;
  },
  async create(delivery) {
    const response = await deliveryApi.post("/deliveries", delivery);
    return response.data;
  },
  async update(id, delivery) {
    const response = await deliveryApi.put(`/deliveries/${id}`, delivery);
    return response.data;
  },
  async updateStatus(id, status, note = "") {
    const response = await deliveryApi.patch(`/deliveries/${id}/status`, { status, note });
    return response.data;
  },
  async remove(id) {
    await deliveryApi.delete(`/deliveries/${id}`);
  },
  async track(code) {
    const response = await deliveryApi.get(
      `/deliveries/tracking/${encodeURIComponent(code)}`,
    );
    return response.data;
  },
};
