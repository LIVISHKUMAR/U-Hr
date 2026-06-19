import React from'react';import ReactDOM from'react-dom/client';import{BrowserRouter}from'react-router-dom';import{ThemeProvider,ToastProvider}from'@uhr/design-system';import{QueryClient,QueryClientProvider}from'@tanstack/react-query';import'./i18n';import App from'./App';import'./index.css';
const queryClient=new QueryClient({defaultOptions:{queries:{retry:1,staleTime:30000}}});
ReactDOM.createRoot(document.getElementById('root')!).render(<React.StrictMode><QueryClientProvider client={queryClient}><BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}><ThemeProvider defaultTheme='minimalism'><ToastProvider><App/></ToastProvider></ThemeProvider></BrowserRouter></QueryClientProvider></React.StrictMode>);

// Register service worker for PWA
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('/sw.js').then(
      reg => console.log('SW registered:', reg.scope),
      err => console.log('SW registration failed:', err)
    );
  });
}
