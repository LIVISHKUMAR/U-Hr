import React from 'react';
import { usePermission } from '../hooks/usePermission';

export interface PermissionGateProps {
  permission?: string;
  anyPermission?: string[];
  role?: string;
  anyRole?: string[];
  fallback?: React.ReactNode;
  children: React.ReactNode;
}

/**
 * Conditionally renders {@code children} based on the current user's
 * permissions / roles. If multiple constraints are provided they all
 * must hold (AND). Pass {@code anyPermission} or {@code anyRole} for
 * OR semantics.
 */
const PermissionGate: React.FC<PermissionGateProps> = ({
  permission,
  anyPermission,
  role,
  anyRole,
  fallback = null,
  children,
}) => {
  const p = usePermission();
  if (permission && !p.hasPermission(permission)) return <>{fallback}</>;
  if (anyPermission && !p.hasAnyPermission(anyPermission)) return <>{fallback}</>;
  if (role && !p.hasRole(role)) return <>{fallback}</>;
  if (anyRole && !p.hasAnyRole(anyRole)) return <>{fallback}</>;
  return <>{children}</>;
};

export default PermissionGate;
