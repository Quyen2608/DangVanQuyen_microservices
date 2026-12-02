import { customerApi } from "./api.js";

export const customerService = {
  async getAll(query = "") {
    const response = await customerApi.get("/customers", {
      params: query ? { q: query } : {},
    });
    return response.data;
  },
  async create(customer) {
    const response = await customerApi.post("/customers", customer);
    return response.data;
  },
  async update(id, customer) {
    const response = await customerApi.put(`/customers/${id}`, customer);
    return response.data;
  },
  async remove(id) {
    await customerApi.delete(`/customers/${id}`);
  },
};
