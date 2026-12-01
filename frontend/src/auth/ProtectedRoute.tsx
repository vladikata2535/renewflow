import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { AccessDenied } from '../components/AccessDenied';
import { FullPageLoader } from '../components/FullPageLoader';
import type { Role } from '../types/auth';
import { useAuth } from './useAuth';

interface ProtectedRouteProps {
  requiredRole?: Role;
}

export function ProtectedRoute({ requiredRole }: ProtectedRouteProps) {
  const { status, user } = useAuth();
  const location = useLocation();

  if (status === 'loading') {
    return <FullPageLoader />;
  }
  if (!user) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }
  if (requiredRole && user.role !== requiredRole) {
    return <AccessDenied />;
  }
  return <Outlet />;
}
