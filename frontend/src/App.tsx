import { Navigate, Route, Routes } from 'react-router-dom';
import { LoginPage } from './auth/LoginPage';
import { ProtectedRoute } from './auth/ProtectedRoute';
import { AppLayout } from './components/AppLayout';
import { NotFound } from './components/NotFound';
import { AuditLogPage } from './features/audit/AuditLogPage';
import { CustomerDetailsPage } from './features/customers/CustomerDetailsPage';
import { DashboardPage } from './features/dashboard/DashboardPage';
import { CustomersPage } from './features/customers/CustomersPage';
import { OffersPage } from './features/offers/OffersPage';
import { RenewalDetailsPage } from './features/renewals/RenewalDetailsPage';
import { RenewalsPage } from './features/renewals/RenewalsPage';
import { RenewalWizardPage } from './features/renewals/RenewalWizardPage';

export function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<Navigate to="/customers" replace />} />
          <Route path="customers" element={<CustomersPage />} />
          <Route path="customers/:customerId" element={<CustomerDetailsPage />} />
          <Route path="customers/:customerId/renew" element={<RenewalWizardPage />} />
          <Route path="renewals" element={<RenewalsPage />} />
          <Route path="renewals/:renewalId" element={<RenewalDetailsPage />} />
          <Route path="admin" element={<ProtectedRoute requiredRole="ADMIN" />}>
            <Route path="offers" element={<OffersPage />} />
            <Route path="audit" element={<AuditLogPage />} />
            <Route path="dashboard" element={<DashboardPage />} />
          </Route>
          <Route path="*" element={<NotFound />} />
        </Route>
      </Route>
    </Routes>
  );
}
