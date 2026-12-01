import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { describe, expect, it, vi } from 'vitest';
import { renderWithProviders } from '../test/renderWithProviders';
import { LoginPage } from './LoginPage';

function invalidCredentialsError() {
  const headers = new AxiosHeaders();
  return new AxiosError('Unauthorized', 'ERR_BAD_REQUEST', { headers }, null, {
    status: 401,
    statusText: 'Unauthorized',
    headers: {},
    config: { headers },
    data: {
      type: 'about:blank',
      title: 'Unauthorized',
      status: 401,
      detail: 'Invalid username or password',
      errorCode: 'INVALID_CREDENTIALS',
    },
  });
}

describe('LoginPage', () => {
  it('shows validation messages and does not submit empty credentials', async () => {
    const login = vi.fn();
    renderWithProviders(<LoginPage />, { auth: { login } });

    await userEvent.click(screen.getByRole('button', { name: 'Sign in' }));

    expect(await screen.findByText('Enter your username')).toBeInTheDocument();
    expect(screen.getByText('Enter your password')).toBeInTheDocument();
    expect(login).not.toHaveBeenCalled();
  });

  it('submits trimmed username with the password', async () => {
    const login = vi.fn().mockResolvedValue(undefined);
    renderWithProviders(<LoginPage />, { auth: { login } });

    await userEvent.type(screen.getByLabelText('Username'), '  agent ');
    await userEvent.type(screen.getByLabelText('Password'), 'agent123');
    await userEvent.click(screen.getByRole('button', { name: 'Sign in' }));

    expect(login).toHaveBeenCalledWith({ username: 'agent', password: 'agent123' });
  });

  it('shows the error returned by the API', async () => {
    const login = vi.fn().mockRejectedValue(invalidCredentialsError());
    renderWithProviders(<LoginPage />, { auth: { login } });

    await userEvent.type(screen.getByLabelText('Username'), 'agent');
    await userEvent.type(screen.getByLabelText('Password'), 'wrong');
    await userEvent.click(screen.getByRole('button', { name: 'Sign in' }));

    expect(await screen.findByText('Invalid username or password')).toBeInTheDocument();
  });

  it('explains that an expired session needs a new sign in', () => {
    renderWithProviders(<LoginPage />, { auth: { logoutReason: 'expired' } });

    expect(screen.getByText('Your session has expired. Please sign in again.')).toBeInTheDocument();
  });
});
