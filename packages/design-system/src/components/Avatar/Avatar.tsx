import React from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface AvatarProps {
  src?: string;
  alt?: string;
  name?: string;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  showOnline?: boolean;
  bordered?: boolean;
}

const sizeMap = {
  sm: { dim: 32, font: '12px', icon: 14 },
  md: { dim: 40, font: '14px', icon: 18 },
  lg: { dim: 56, font: '20px', icon: 24 },
  xl: { dim: 80, font: '28px', icon: 32 },
};

const avatarColors = ['#FF6B35', '#4ECDC4', '#2563EB', '#06D6A0', '#EF476F', '#118AB2', '#F59E0B', '#8B5CF6', '#EC4899', '#14B8A6'];

function getInitials(name: string): string {
  return name.split(' ').map(n => n[0]).join('').substring(0, 2).toUpperCase();
}

export const Avatar: React.FC<AvatarProps> = ({ src, alt, name = '', size = 'md', showOnline = false, bordered = false }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const s = sizeMap[size];
  const bgColor = avatarColors[name.charCodeAt(0) % avatarColors.length];
  const dim = s.dim;

  return (
    <div style={{ position: 'relative', display: 'inline-flex' }} aria-label={alt || name} role="img">
      {src ? (
        <img
          src={src}
          alt={alt || name}
          style={{
            width: dim, height: dim, borderRadius: isNeo ? '8px' : '50%',
            objectFit: 'cover', border: bordered ? (isNeo ? '2px solid #000' : '2px solid #fff') : 'none',
            boxShadow: bordered ? '0 2px 4px rgba(0,0,0,0.1)' : 'none',
          }}
        />
      ) : (
        <div
          style={{
            width: dim, height: dim, borderRadius: isNeo ? '8px' : '50%',
            backgroundColor: bgColor, color: '#fff',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            fontWeight: isNeo ? 700 : 600, fontSize: s.font,
            border: bordered ? (isNeo ? '2px solid #000' : '2px solid #fff') : 'none',
            boxShadow: bordered ? '0 2px 4px rgba(0,0,0,0.1)' : 'none',
          }}
        >
          {getInitials(name)}
        </div>
      )}
      {showOnline && (
        <span
          style={{
            position: 'absolute', bottom: 0, right: 0,
            width: size === 'xl' ? 16 : size === 'lg' ? 14 : 12,
            height: size === 'xl' ? 16 : size === 'lg' ? 14 : 12,
            backgroundColor: '#22C55E', borderRadius: '50%',
            border: '2.5px solid var(--color-surface,#fff)',
            boxShadow: '0 1px 3px rgba(0,0,0,0.15)',
          }}
          title="Online"
        />
      )}
    </div>
  );
};
