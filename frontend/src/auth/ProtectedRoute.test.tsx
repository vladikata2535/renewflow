import { screen } from '@testing-library/react';
import { Route, Routes } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { agent } from '../test/fixtures';
import { renderWithProviders } from '../test/renderWithProviders';
import { ProtectedRoute } from './ProtectedRoute';

function routes() {
  return (
    <Routes>
      <Route path="/login" element={<p>Login screen</p>} />
      <Route element={<ProtectedRoute />}>
        <Route path="/customers" element={<p>Customer list</p>} />
      </Route>
      <Route element={<ProtectedRoute requiredRole="ADMIN" />}>
        <Route path="/admin/offers" element={<p>Offer management</p>} />
      </Route>
    </Routes>
  );
}

describe('ProtectedRoute', () => {
  it('redirects anonymous users to the login page', () => {
    renderWithProviders(routes(), { route: '/customers', auth: { status: 'anonymous' } });

    expect(screen.getByText('Login screen')).toBeInTheDocument();
    expect(screen.queryByText('Customer list')).not.toBeInTheDocument();
  });

  it('shows a loader while the session is being restored', () => {
    renderWithProviders(routes(), { route: '/customers', auth: { status: 'loading' } });

    expect(screen.getByRole('status', { name: 'Loading' })).toBeInTheDocument();
  });

  it('renders the page for an authenticated user', () => {
    renderWithProviders(routes(), {
      route: '/customers',
      auth: { status: 'authenticated', user: agent },
    });

    expect(screen.getByText('Customer list')).toBeInTheDocument();
  });

  it('denies admin pages to agents', () => {
    renderWithProviders(routes(), {
      route: '/admin/offers',
      auth: { status: 'authenticated', user: agent },
    });

    expect(screen.getByText('Access denied')).toBeInTheDocument();
    expect(screen.queryByText('Offer management')).not.toBeInTheDocument();
  });
});
