import { Skeleton } from '@mui/material';
import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { LoginPage } from './auth/LoginPage';
import { ProtectedRoute } from './auth/ProtectedRoute';
import { AppLayout } from './components/AppLayout';
import { NotFound } from './components/NotFound';
import { CustomerDetailsPage } from './features/customers/CustomerDetailsPage';
import { CustomersPage } from './features/customers/CustomersPage';
import { RenewalDetailsPage } from './features/renewals/RenewalDetailsPage';
import { RenewalsPage } from './features/renewals/RenewalsPage';
import { RenewalWizardPage } from './features/renewals/RenewalWizardPage';

const OffersPage = lazy(() =>
  import('./features/offers/OffersPage').then((module) => ({ default: module.OffersPage })),
);
const AuditLogPage = lazy(() =>
  import('./features/audit/AuditLogPage').then((module) => ({ default: module.AuditLogPage })),
);
const DashboardPage = lazy(() =>
  import('./features/dashboard/DashboardPage').then((module) => ({
    default: module.DashboardPage,
  })),
);

const pageFallback = <Skeleton variant="rounded" height={360} />;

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
            <Route
              path="offers"
              element={
                <Suspense fallback={pageFallback}>
                  <OffersPage />
                </Suspense>
              }
            />
            <Route
              path="audit"
              element={
                <Suspense fallback={pageFallback}>
                  <AuditLogPage />
                </Suspense>
              }
            />
            <Route
              path="dashboard"
              element={
                <Suspense fallback={pageFallback}>
                  <DashboardPage />
                </Suspense>
              }
            />
          </Route>
          <Route path="*" element={<NotFound />} />
        </Route>
      </Route>
    </Routes>
  );
}
