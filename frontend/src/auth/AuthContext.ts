import { createContext } from 'react';
import type { CurrentUser, LoginCredentials } from '../types/auth';

export type AuthStatus = 'loading' | 'authenticated' | 'anonymous';

export type LogoutReason = 'user' | 'expired';

export interface AuthContextValue {
  status: AuthStatus;
  user: CurrentUser | null;
  logoutReason: LogoutReason | null;
  login: (credentials: LoginCredentials) => Promise<void>;
  logout: (reason?: LogoutReason) => void;
}

export const AuthContext = createContext<AuthContextValue | null>(null);
