import { assignmentApi, driverApi, employeeApi, paymentApi } from "./api.js";

export const driverService = {
  async getAll() { return (await driverApi.get("/drivers")).data; },
  async create(value) { return (await driverApi.post("/drivers", value)).data; },
  async update(id, value) { return (await driverApi.put(`/drivers/${id}`, value)).data; },
  async remove(id) { await driverApi.delete(`/drivers/${id}`); },
  async setAvailability(id, available) {
    return (await driverApi.patch(`/drivers/${id}/availability`, { available })).data;
  },
};

export const assignmentService = {
  async getAll() { return (await assignmentApi.get("/assignments")).data; },
  async create(value) { return (await assignmentApi.post("/assignments", value)).data; },
  async update(id, value) { return (await assignmentApi.put(`/assignments/${id}`, value)).data; },
  async remove(id) { await assignmentApi.delete(`/assignments/${id}`); },
  async recordResult(id, status) {
    return (await assignmentApi.patch(`/assignments/${id}/result`, { status })).data;
  },
};

export const paymentService = {
  async getAll() { return (await paymentApi.get("/payments")).data; },
  async create(value) { return (await paymentApi.post("/payments", value)).data; },
  async update(id, value) { return (await paymentApi.put(`/payments/${id}`, value)).data; },
  async remove(id) { await paymentApi.delete(`/payments/${id}`); },
  async simulateOnline(id) { return (await paymentApi.post(`/payments/${id}/simulate-online`)).data; },
  async reconcileCod(id) { return (await paymentApi.patch(`/payments/${id}/reconcile-cod`)).data; },
  async refund(id) { return (await paymentApi.post(`/payments/${id}/refund`)).data; },
};

export const employeeService = {
  async getAll() { return (await employeeApi.get("/employees")).data; },
  async create(value) { return (await employeeApi.post("/employees", value)).data; },
  async update(id, value) { return (await employeeApi.put(`/employees/${id}`, value)).data; },
  async remove(id) { await employeeApi.delete(`/employees/${id}`); },
};
