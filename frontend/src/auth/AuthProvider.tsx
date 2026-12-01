import { useQueryClient } from '@tanstack/react-query';
import { type ReactNode, useCallback, useEffect, useMemo, useState } from 'react';
import { fetchCurrentUser, login as requestLogin } from '../api/authApi';
import { onSessionExpired, refreshAccessToken } from '../api/client';
import type { CurrentUser, LoginCredentials } from '../types/auth';
import {
  AuthContext,
  type AuthContextValue,
  type AuthStatus,
  type LogoutReason,
} from './AuthContext';
import { tokenStorage } from './tokenStorage';

interface AuthState {
  status: AuthStatus;
  user: CurrentUser | null;
  logoutReason: LogoutReason | null;
}

function initialState(): AuthState {
  return {
    status: tokenStorage.getRefreshToken() ? 'loading' : 'anonymous',
    user: null,
    logoutReason: null,
  };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [state, setState] = useState<AuthState>(initialState);

  const logout = useCallback(
    (reason: LogoutReason = 'user') => {
      tokenStorage.clear();
      queryClient.clear();
      setState({ status: 'anonymous', user: null, logoutReason: reason });
    },
    [queryClient],
  );

  const login = useCallback(async (credentials: LoginCredentials) => {
    tokenStorage.store(await requestLogin(credentials));
    const user = await fetchCurrentUser();
    setState({ status: 'authenticated', user, logoutReason: null });
  }, []);

  useEffect(() => {
    onSessionExpired(() => logout('expired'));
    return () => onSessionExpired(null);
  }, [logout]);

  useEffect(() => {
    if (state.status !== 'loading') {
      return;
    }
    let active = true;
    refreshAccessToken()
      .then(fetchCurrentUser)
      .then((user) => {
        if (active) {
          setState({ status: 'authenticated', user, logoutReason: null });
        }
      })
      .catch(() => {
        if (active) {
          tokenStorage.clear();
          setState({ status: 'anonymous', user: null, logoutReason: 'expired' });
        }
      });
    return () => {
      active = false;
    };
  }, [state.status]);

  const value = useMemo<AuthContextValue>(
    () => ({ ...state, login, logout }),
    [state, login, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
