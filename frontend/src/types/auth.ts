export type Role = 'AGENT' | 'ADMIN';

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface CurrentUser {
  username: string;
  fullName: string;
  role: Role;
}

export interface LoginCredentials {
  username: string;
  password: string;
}
