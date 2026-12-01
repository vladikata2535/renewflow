import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios';
import { tokenStorage } from '../auth/tokenStorage';
import type { TokenResponse } from '../types/auth';

export const API_BASE_URL = '/api/v1';

const ENDPOINTS_WITHOUT_REFRESH = ['/auth/login', '/auth/refresh'];

type RetriableRequestConfig = InternalAxiosRequestConfig & { retried?: boolean };

export const apiClient = axios.create({ baseURL: API_BASE_URL });

let sessionExpiredListener: (() => void) | null = null;
let refreshInFlight: Promise<string> | null = null;

export function onSessionExpired(listener: (() => void) | null): void {
  sessionExpiredListener = listener;
}

export function refreshAccessToken(): Promise<string> {
  refreshInFlight ??= requestNewTokens().finally(() => {
    refreshInFlight = null;
  });
  return refreshInFlight;
}

async function requestNewTokens(): Promise<string> {
  const refreshToken = tokenStorage.getRefreshToken();
  if (!refreshToken) {
    throw new Error('No refresh token available');
  }
  const { data } = await axios.post<TokenResponse>(`${API_BASE_URL}/auth/refresh`, {
    refreshToken,
  });
  tokenStorage.store(data);
  return data.accessToken;
}

function shouldRefresh(
  error: AxiosError,
): error is AxiosError & { config: RetriableRequestConfig } {
  const config = error.config as RetriableRequestConfig | undefined;
  return (
    error.response?.status === 401 &&
    config !== undefined &&
    !config.retried &&
    !ENDPOINTS_WITHOUT_REFRESH.includes(config.url ?? '')
  );
}

apiClient.interceptors.request.use((config) => {
  const accessToken = tokenStorage.getAccessToken();
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (!axios.isAxiosError(error) || !shouldRefresh(error)) {
      throw error;
    }
    const config = error.config;
    config.retried = true;
    let accessToken: string;
    try {
      accessToken = await refreshAccessToken();
    } catch {
      tokenStorage.clear();
      sessionExpiredListener?.();
      throw error;
    }
    config.headers.Authorization = `Bearer ${accessToken}`;
    return apiClient(config);
  },
);
