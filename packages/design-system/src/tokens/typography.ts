export interface TypographyTokens {
  fontFamilyHeading: string; fontFamilyBody: string; fontFamilyMono: string;
  fontSizeXs: string; fontSizeSm: string; fontSizeBase: string;
  fontSizeLg: string; fontSizeXl: string; fontSize2xl: string;
  fontSize3xl: string; fontSize4xl: string; fontSize5xl: string; fontSize6xl: string;
  fontWeightRegular: number; fontWeightMedium: number;
  fontWeightSemibold: number; fontWeightBold: number;
  fontWeightExtrabold: number; fontWeightBlack: number;
  lineHeightTight: number; lineHeightSnug: number;
  lineHeightNormal: number; lineHeightRelaxed: number;
  letterSpacingTight: string; letterSpacingNormal: string; letterSpacingWide: string;
}

export const neoTypography: TypographyTokens = {
  fontFamilyHeading: 'Space Grotesk, system-ui, sans-serif',
  fontFamilyBody: 'Inter, -apple-system, BlinkMacSystemFont, sans-serif',
  fontFamilyMono: 'JetBrains Mono, Menlo, monospace',
  fontSizeXs: '12px', fontSizeSm: '14px', fontSizeBase: '16px',
  fontSizeLg: '18px', fontSizeXl: '20px', fontSize2xl: '24px',
  fontSize3xl: '30px', fontSize4xl: '36px', fontSize5xl: '48px', fontSize6xl: '60px',
  fontWeightRegular: 400, fontWeightMedium: 500,
  fontWeightSemibold: 600, fontWeightBold: 700,
  fontWeightExtrabold: 800, fontWeightBlack: 900,
  lineHeightTight: 1.2, lineHeightSnug: 1.375,
  lineHeightNormal: 1.5, lineHeightRelaxed: 1.625,
  letterSpacingTight: '-0.025em', letterSpacingNormal: '0', letterSpacingWide: '0.025em',
};

export const minTypography: TypographyTokens = {
  fontFamilyHeading: 'Inter, -apple-system, BlinkMacSystemFont, sans-serif',
  fontFamilyBody: 'Inter, -apple-system, BlinkMacSystemFont, sans-serif',
  fontFamilyMono: 'JetBrains Mono, Menlo, monospace',
  fontSizeXs: '11px', fontSizeSm: '12px', fontSizeBase: '14px',
  fontSizeLg: '16px', fontSizeXl: '18px', fontSize2xl: '20px',
  fontSize3xl: '24px', fontSize4xl: '28px', fontSize5xl: '32px', fontSize6xl: '36px',
  fontWeightRegular: 400, fontWeightMedium: 500,
  fontWeightSemibold: 600, fontWeightBold: 700,
  fontWeightExtrabold: 700, fontWeightBlack: 700,
  lineHeightTight: 1.25, lineHeightSnug: 1.375,
  lineHeightNormal: 1.5, lineHeightRelaxed: 1.625,
  letterSpacingTight: '-0.02em', letterSpacingNormal: '0', letterSpacingWide: '0.01em',
};
