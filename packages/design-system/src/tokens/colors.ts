export interface ColorTokens {
  primary: string; primaryHover: string; primaryLight: string;
  secondary: string; secondaryHover: string;
  accent: string; accentHover: string;
  success: string; successBg: string; successBorder: string;
  warning: string; warningBg: string; warningBorder: string;
  error: string; errorBg: string; errorBorder: string;
  info: string; infoBg: string; infoBorder: string;
  dark: string; darkSoft: string; medium: string; light: string;
  surface: string; surfaceElevated: string; surfaceOverlay: string; cream: string;
  border: string; borderLight: string; borderFocus: string;
  textPrimary: string; textSecondary: string; textTertiary: string;
  textInverse: string; textLink: string; textDisabled: string;
  skeleton: string; focus: string;
}

export const neoColors: ColorTokens = {
  primary: '#FF6B35', primaryHover: '#E55A2B', primaryLight: '#FFF0EB',
  secondary: '#4ECDC4', secondaryHover: '#3DBDB5',
  accent: '#FFE66D', accentHover: '#FFD93D',
  success: '#06D6A0', successBg: '#E8FDF5', successBorder: '#A7F3D0',
  warning: '#F59E0B', warningBg: '#FFFBEB', warningBorder: '#FDE68A',
  error: '#EF476F', errorBg: '#FFE8EC', errorBorder: '#FECDD3',
  info: '#118AB2', infoBg: '#E6F4F9', infoBorder: '#BAE6FD',
  dark: '#1A1A2E', darkSoft: '#2D2D44', medium: '#4A4A5A', light: '#F7F7F7',
  surface: '#FFFFFF', surfaceElevated: '#FFFFFF', surfaceOverlay: 'rgba(0,0,0,0.7)', cream: '#FFF8E7',
  border: '#000000', borderLight: '#333333', borderFocus: '#FF6B35',
  textPrimary: '#1A1A2E', textSecondary: '#4A4A5A', textTertiary: '#6A6A7A',
  textInverse: '#FFFFFF', textLink: '#FF6B35', textDisabled: '#999999',
  skeleton: '#E5E5E5', focus: '#FF6B35',
};

export const minColors: ColorTokens = {
  primary: '#2563EB', primaryHover: '#1D4ED8', primaryLight: '#DBEAFE',
  secondary: '#64748B', secondaryHover: '#475569',
  accent: '#0EA5E9', accentHover: '#0284C7',
  success: '#10B981', successBg: '#ECFDF5', successBorder: '#A7F3D0',
  warning: '#F59E0B', warningBg: '#FFFBEB', warningBorder: '#FDE68A',
  error: '#EF4444', errorBg: '#FEF2F2', errorBorder: '#FECDD3',
  info: '#3B82F6', infoBg: '#EFF6FF', infoBorder: '#BFDBFE',
  dark: '#0F172A', darkSoft: '#1E293B', medium: '#64748B', light: '#F1F5F9',
  surface: '#FFFFFF', surfaceElevated: '#F8FAFC', surfaceOverlay: 'rgba(15,23,42,0.5)', cream: '#F8FAFC',
  border: '#E2E8F0', borderLight: '#F1F5F9', borderFocus: '#2563EB',
  textPrimary: '#0F172A', textSecondary: '#64748B', textTertiary: '#94A3B8',
  textInverse: '#FFFFFF', textLink: '#2563EB', textDisabled: '#CBD5E1',
  skeleton: '#E2E8F0', focus: '#2563EB',
};
