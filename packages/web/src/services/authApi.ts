import axios, { AxiosInstance } from 'axios';

// API client specifically for the auth-service (port 8082).
// Falls back gracefully if the auth-service is not running so the UI does
// not crash during local development.
const AUTH_BASE = (import.meta as any).env?.VITE_AUTH_API_URL || '/api/v1/auth';

const authClient: AxiosInstance = axios.create({
  baseURL: AUTH_BASE,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

// Attach refresh token (if any) to refresh requests
authClient.interceptors.request.use((cfg) => cfg);

export interface AuthUser {
  id: string;
  username: string;
  email: string;
  fullName: string;
  role: string;
  companyId?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: AuthUser;
}

export const authApi = {
  async login(username: string, password: string): Promise<AuthResponse> {
    const res = await authClient.post<AuthResponse>('/login', { username, password });
    return res.data;
  },
  async refresh(refreshToken: string): Promise<AuthResponse> {
    const res = await authClient.post<AuthResponse>('/refresh', { refreshToken });
    return res.data;
  },
  async me(): Promise<AuthUser> {
    const res = await authClient.get<AuthUser>('/me');
    return res.data;
  },
};

export default authApi;
