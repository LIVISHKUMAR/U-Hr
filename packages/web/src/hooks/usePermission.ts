import { useAuthStore, userHasAnyRole, userHasPermission, User } from '../store/authStore';

export interface PermissionState {
  user: User | null;
  isAuthenticated: boolean;
  hasRole: (role: string) => boolean;
  hasAnyRole: (roles: string[]) => boolean;
  hasPermission: (code: string) => boolean;
  hasAnyPermission: (codes: string[]) => boolean;
}

/**
 * Permission helpers backed by the auth store. Works against the RBAC v2
 * {@code permissions} and {@code roles} claims populated by the
 * auth-service login response. SUPER_ADMIN always returns true.
 */
export const usePermission = (): PermissionState => {
  const user = useAuthStore((s) => s.user);
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);

  const isSuperAdmin =
    user?.role === 'SUPER_ADMIN' || (user?.roles?.includes('SUPER_ADMIN') ?? false);

  return {
    user,
    isAuthenticated,
    hasRole: (role: string) => isSuperAdmin || userHasAnyRole(user, [role]),
    hasAnyRole: (roles: string[]) => isSuperAdmin || userHasAnyRole(user, roles),
    hasPermission: (code: string) => isSuperAdmin || userHasPermission(user, code),
    hasAnyPermission: (codes: string[]) =>
      isSuperAdmin || codes.some((c) => userHasPermission(user, c)),
  };
};
