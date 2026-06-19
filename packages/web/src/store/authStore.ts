import { create } from 'zustand';

export interface User {
  id: string;
  name: string;
  username: string;
  email: string;
  role: string;
  avatar?: string;
  /** RBAC v2: all effective roles for the user (union of legacy + user_roles). */
  roles?: string[];
  /** RBAC v2: permission codes the user has been granted (e.g. 'employee.read'). */
  permissions?: string[];
}

interface AuthState {
  user: User | null;
  token: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  login: (user: User, token: string, refreshToken?: string) => void;
  logout: () => void;
  setUser: (user: User) => void;
}

const TOKEN_KEY = 'uhr-token';
const REFRESH_KEY = 'uhr-refresh-token';
const USER_KEY = 'uhr-user';

const readUser = (): User | null => {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? (JSON.parse(raw) as User) : null;
  } catch {
    return null;
  }
};

const normalise = (u: User | null): User | null => {
  if (!u) return null;
  const roles = u.roles && u.roles.length > 0 ? u.roles : u.role ? [u.role] : [];
  return { ...u, roles };
};

export const useAuthStore = create<AuthState>((set) => ({
  user: normalise(readUser()),
  token: localStorage.getItem(TOKEN_KEY),
  refreshToken: localStorage.getItem(REFRESH_KEY),
  isAuthenticated: !!localStorage.getItem(TOKEN_KEY),
  login: (user, token, refreshToken) => {
    const merged = normalise(user)!;
    localStorage.setItem(TOKEN_KEY, token);
    if (refreshToken) localStorage.setItem(REFRESH_KEY, refreshToken);
    localStorage.setItem(USER_KEY, JSON.stringify(merged));
    set({ user: merged, token, refreshToken: refreshToken ?? null, isAuthenticated: true });
  },
  logout: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(REFRESH_KEY);
    localStorage.removeItem(USER_KEY);
    set({ user: null, token: null, refreshToken: null, isAuthenticated: false });
  },
  setUser: (user) => {
    const merged = normalise(user)!;
    localStorage.setItem(USER_KEY, JSON.stringify(merged));
    set({ user: merged });
  },
}));

/** Helper: does the current user have a given permission code? */
export const userHasPermission = (u: User | null, code: string): boolean => {
  if (!u) return false;
  if (u.permissions && u.permissions.includes(code)) return true;
  // Permission-style fallback: SUPER_ADMIN always has everything
  return u.role === 'SUPER_ADMIN' || (u.roles?.includes('SUPER_ADMIN') ?? false);
};

/** Helper: does the current user have any of the supplied roles? */
export const userHasAnyRole = (u: User | null, roles: string[]): boolean => {
  if (!u) return false;
  if (u.roles && u.roles.some((r) => roles.includes(r))) return true;
  return roles.includes(u.role);
};
