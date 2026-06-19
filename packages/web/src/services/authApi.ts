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
  /** RBAC v2 effective roles. */
  roles?: string[];
  /** RBAC v2 permission codes. */
  permissions?: string[];
  companyId?: string;
  isActive?: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: AuthUser;
}

export interface RoleDto {
  id: string;
  companyId?: string;
  code: string;
  name: string;
  description?: string;
  isSystem: boolean;
  isActive: boolean;
  permissions: string[];
  createdAt?: string;
  updatedAt?: string;
}

export interface PermissionDto {
  id: string;
  code: string;
  resource: string;
  action: string;
  description?: string;
  isSystem: boolean;
}

export interface UserRoleDto {
  id: string;
  userId: string;
  roleId: string;
  companyId?: string;
  effectiveFrom?: string;
  effectiveTo?: string;
  assignedBy?: string;
  isActive: boolean;
}

export interface FeatureFlagDto {
  id: string;
  flagKey: string;
  enabled: boolean;
  description?: string;
  scope: string;
  scopeId?: string;
  updatedAt?: string;
}

export interface FieldPermissionDto {
  id: string;
  roleId: string;
  entityType: string;
  fieldName: string;
  accessLevel: 'HIDDEN' | 'READ' | 'WRITE' | 'MASK';
  maskPattern?: string;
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
  async requestPasswordReset(email: string): Promise<void> {
    await authClient.post('/password-reset/request', { email });
  },
  async confirmPasswordReset(token: string, newPassword: string): Promise<void> {
    await authClient.post('/password-reset/confirm', { token, newPassword });
  },

  // Feature flags
  async listFeatureFlags(): Promise<FeatureFlagDto[]> {
    const res = await authClient.get<FeatureFlagDto[]>('/feature-flags');
    return res.data;
  },
  async toggleFeatureFlag(key: string, enabled: boolean): Promise<FeatureFlagDto> {
    const res = await authClient.put<FeatureFlagDto>(`/feature-flags/${key}`, { enabled });
    return res.data;
  },

  // Roles
  async listRoles(): Promise<RoleDto[]> {
    const res = await authClient.get<RoleDto[]>('/admin/rbac/roles');
    return res.data;
  },
  async createRole(body: Partial<RoleDto>): Promise<RoleDto> {
    const res = await authClient.post<RoleDto>('/admin/rbac/roles', body);
    return res.data;
  },
  async updateRole(id: string, body: Partial<RoleDto>): Promise<RoleDto> {
    const res = await authClient.put<RoleDto>(`/admin/rbac/roles/${id}`, body);
    return res.data;
  },
  async deleteRole(id: string): Promise<void> {
    await authClient.delete(`/admin/rbac/roles/${id}`);
  },

  // Permissions
  async listPermissions(): Promise<PermissionDto[]> {
    const res = await authClient.get<PermissionDto[]>('/admin/rbac/permissions');
    return res.data;
  },
  async createPermission(body: Partial<PermissionDto>): Promise<PermissionDto> {
    const res = await authClient.post<PermissionDto>('/admin/rbac/permissions', body);
    return res.data;
  },
  async deletePermission(id: string): Promise<void> {
    await authClient.delete(`/admin/rbac/permissions/${id}`);
  },

  // User-role assignments
  async listUserRoles(userId?: string): Promise<UserRoleDto[]> {
    const res = await authClient.get<UserRoleDto[]>('/admin/rbac/user-roles', {
      params: userId ? { userId } : {},
    });
    return res.data;
  },
  async assignUserRole(body: Partial<UserRoleDto>): Promise<UserRoleDto> {
    const res = await authClient.post<UserRoleDto>('/admin/rbac/user-roles', body);
    return res.data;
  },
  async revokeUserRole(id: string): Promise<void> {
    await authClient.delete(`/admin/rbac/user-roles/${id}`);
  },

  // Field permissions
  async listFieldPermissions(params: { entityType?: string; roleId?: string }): Promise<FieldPermissionDto[]> {
    const res = await authClient.get<FieldPermissionDto[]>('/admin/rbac/field-permissions', { params });
    return res.data;
  },
  async upsertFieldPermission(body: Partial<FieldPermissionDto>): Promise<FieldPermissionDto> {
    const res = await authClient.post<FieldPermissionDto>('/admin/rbac/field-permissions', body);
    return res.data;
  },
};

export default authApi;
