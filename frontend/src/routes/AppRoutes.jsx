import { Navigate, Route, Routes } from "react-router-dom";
import AdminLayout from "../layouts/AdminLayout.jsx";
import ClientLayout from "../layouts/ClientLayout.jsx";
import AdminDashboardPage from "../pages/admin/AdminDashboardPage.jsx";
import CustomerAdminPage from "../pages/admin/CustomerAdminPage.jsx";
import DeliveryAdminPage from "../pages/admin/DeliveryAdminPage.jsx";
import OperationsAdminPage from "../pages/admin/OperationsAdminPage.jsx";
import ClientPage from "../pages/client/ClientPage.jsx";
import TrackingPage from "../pages/client/TrackingPage.jsx";

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<ClientLayout />}>
        <Route index element={<ClientPage />} />
        <Route path="track" element={<TrackingPage />} />
      </Route>
      <Route path="admin" element={<AdminLayout />}>
        <Route index element={<AdminDashboardPage />} />
        <Route path="customers" element={<CustomerAdminPage />} />
        <Route path="deliveries" element={<DeliveryAdminPage />} />
        <Route path=":resource" element={<OperationsAdminPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
