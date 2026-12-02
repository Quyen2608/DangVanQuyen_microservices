import axios from "axios";

const createApi = (baseURL) =>
  axios.create({
    baseURL,
    timeout: 10000,
    headers: { "Content-Type": "application/json" },
  });

export const customerApi = createApi(
  import.meta.env.VITE_CUSTOMER_API_URL || "http://localhost:8081/api",
);
export const deliveryApi = createApi(
  import.meta.env.VITE_DELIVERY_API_URL || "http://localhost:8082/api",
);
export const driverApi = createApi(
  import.meta.env.VITE_DRIVER_API_URL || "http://localhost:8083/api",
);
export const assignmentApi = createApi(
  import.meta.env.VITE_ASSIGNMENT_API_URL || "http://localhost:8084/api",
);
export const paymentApi = createApi(
  import.meta.env.VITE_PAYMENT_API_URL || "http://localhost:8085/api",
);
export const employeeApi = createApi(
  import.meta.env.VITE_EMPLOYEE_API_URL || "http://localhost:8086/api",
);

export function getApiError(error) {
  const body = error.response?.data;
  if (body?.errors && Object.keys(body.errors).length > 0) {
    return Object.values(body.errors).join(" · ");
  }
  return body?.message || error.message || "Đã xảy ra lỗi. Vui lòng thử lại.";
}
