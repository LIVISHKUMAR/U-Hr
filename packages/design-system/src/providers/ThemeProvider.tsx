import React,{createContext,useContext,useState,useEffect,useCallback,useId}from'react';
import{neobrutalismTheme}from'../themes/neobrutalism';
import{minimalismTheme}from'../themes/minimalism';

export type ThemeName='neobrutalism'|'minimalism';
export type ColorMode='light'|'dark';

interface ThemeContextValue{
  theme:ThemeName;
  colorMode:ColorMode;
  setTheme:(t:ThemeName)=>void;
  toggleTheme:()=>void;
  setColorMode:(m:ColorMode)=>void;
  toggleColorMode:()=>void;
  tokens:Record<string,any>;
}

const ThemeContext=createContext<ThemeContextValue|undefined>(undefined);
const STORAGE_KEY='uhr-theme';
const COLOR_MODE_KEY='uhr-color-mode';

function injectGlobalStyles(){
  const styleId='uhr-design-system-styles';
  if(typeof document!=='undefined'&&!document.getElementById(styleId)){
    const style=document.createElement('style');
    style.id=styleId;
    style.textContent=`
      [data-theme] *, [data-theme] *::before, [data-theme] *::after {
        transition: background-color var(--transition-duration, 150ms) var(--transition-ease, ease),
                    color var(--transition-duration, 150ms) var(--transition-ease, ease),
                    border-color var(--transition-duration, 150ms) var(--transition-ease, ease),
                    box-shadow var(--transition-duration, 150ms) var(--transition-ease, ease);
      }
      [data-theme] button:not(:disabled):hover {
        filter: brightness(0.95);
        transform: translateY(-1px);
      }
      [data-theme] button:not(:disabled):active {
        filter: brightness(0.9);
        transform: translateY(0);
      }
      [data-theme] input:hover, [data-theme] select:hover, [data-theme] textarea:hover {
        border-color: var(--color-primary-hover) !important;
      }
      [data-theme] input:focus, [data-theme] select:focus, [data-theme] textarea:focus {
        outline: none;
        box-shadow: var(--color-primary) 0 0 0 2px !important;
      }
      @media (max-width: 768px) {
        .uhr-nav { transform: translateX(-100%); }
        .uhr-nav.uhr-nav-open { transform: translateX(0); }
        .uhr-nav-toggle { display: flex !important; }
      }
    `;
    document.head.appendChild(style);
  }
}

export function ThemeProvider({
  children,
  defaultTheme='minimalism',
  defaultColorMode='light',
}: {
  children:React.ReactNode;
  defaultTheme?:ThemeName;
  defaultColorMode?:ColorMode;
}){
  const[theme,setThemeState]=useState<ThemeName>(()=>{
    if(typeof window!=='undefined'){
      const s=localStorage.getItem(STORAGE_KEY);
      if(s==='neobrutalism'||s==='minimalism')return s;
    }
    return defaultTheme;
  });
  const[colorMode,setColorModeState]=useState<ColorMode>(()=>{
    if(typeof window!=='undefined'){
      const s=localStorage.getItem(COLOR_MODE_KEY);
      if(s==='light'||s==='dark')return s;
      try{if(window.matchMedia('(prefers-color-scheme: dark)').matches)return 'dark';}catch(e){}
    }
    return defaultColorMode;
  });

  useEffect(()=>{injectGlobalStyles();},[]);

  useEffect(()=>{
    const root=document.documentElement;
    root.setAttribute('data-theme',theme);
    root.setAttribute('data-color-mode',colorMode);
    localStorage.setItem(STORAGE_KEY,theme);
    localStorage.setItem(COLOR_MODE_KEY,colorMode);
    const tokens=theme==='neobrutalism'?neobrutalismTheme:minimalismTheme;
    Object.entries(tokens.cssVars).forEach(([k,v])=>root.style.setProperty(k,v));
    if(colorMode==='dark'&&tokens.cssVarsDark){
      Object.entries(tokens.cssVarsDark).forEach(([k,v])=>root.style.setProperty(k,v));
    }
  },[theme,colorMode]);

  const setTheme=useCallback((t:ThemeName)=>setThemeState(t),[]);
  const toggleTheme=useCallback(()=>setThemeState(p=>p==='neobrutalism'?'minimalism':'neobrutalism'),[]);
  const setColorMode=useCallback((m:ColorMode)=>setColorModeState(m),[]);
  const toggleColorMode=useCallback(()=>setColorModeState(p=>p==='light'?'dark':'light'),[]);
  const tokens=theme==='neobrutalism'?neobrutalismTheme:minimalismTheme;

  return(
    <ThemeContext.Provider value={{theme,colorMode,setTheme,toggleTheme,setColorMode,toggleColorMode,tokens}}>
      {children}
    </ThemeContext.Provider>
  );
}

export function useTheme(){
  const ctx=useContext(ThemeContext);
  if(!ctx)throw new Error('useTheme must be used within ThemeProvider');
  return ctx;
}
