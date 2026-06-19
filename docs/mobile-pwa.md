# Mobile / PWA (Phase 3.9)

Progressive Web App support with offline caching, responsive design, and mobile-friendly UI.

## PWA Manifest

`public/manifest.json`:
- **name**: "U Hr - HRIM Platform"
- **display**: standalone (no browser chrome)
- **theme_color**: #2563EB
- **background_color**: #F1F5F9
- **shortcuts**: Dashboard, My Attendance, My Leave, Inbox
- **icons**: 192×192 and 512×512 (SVG placeholders in `public/icons/`)

## Service Worker

`public/sw.js`:
- **Install**: Pre-caches static assets (index.html, manifest.json)
- **Fetch strategy**:
  - `/api/*` → **Network-first** with cache fallback (short-lived API cache)
  - Everything else → **Cache-first** with network fallback (static cache)
- **Activate**: Cleans up old caches on version bump
- **Push notifications**: Basic handler (shows notification, opens URL on click)
- **Cache names**: `uhr-static-v1`, `uhr-api-v1`, `uhr-v1`

## Registration

In `src/main.tsx`:
```js
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('/sw.js');
  });
}
```

## HTML Meta Tags

`index.html` updated with:
- `<meta name="viewport" content="width=device-width,initial-scale=1.0,viewport-fit=cover,maximum-scale=5"/>`
- `<meta name="theme-color" content="#2563EB"/>`
- `<meta name="apple-mobile-web-app-capable" content="yes"/>`
- `<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent"/>`
- `<meta name="mobile-web-app-capable" content="yes"/>`
- `<link rel="manifest" href="/manifest.json"/>`
- `<link rel="apple-touch-icon" href="/icons/icon-192.png"/>`

## Responsive CSS

Added to `src/index.css`:

- **768px breakpoint**: Single-column grids, stacked headers, wrapped tabs, scrollable tables, stacked forms
- **480px breakpoint**: Single-column stats, compact tab buttons
- **Touch targets**: 44px minimum for buttons/inputs on touch devices
- **Safe area padding**: Respects notched phones via `env(safe-area-inset-*)`

### CSS Classes

| Class | Behavior at ≤768px |
|-------|-------------------|
| `.uhr-page-grid` | → 1 column |
| `.uhr-page-grid-2` | → 1 column |
| `.uhr-page-grid-3` | → 1 column |
| `.uhr-page-grid-4` | → 1 column |
| `.uhr-page-stats` | → 2 columns (480px → 1) |
| `.uhr-page-table-wrap` | Horizontal scroll |
| `.uhr-page-form` | Stacked layout |
| `.uhr-page-actions` | Wrapped, equal-width buttons |
| `.uhr-page-modal` | Full-width with margin |

## Key Decisions

- **Service worker uses cache versioning** — bump `CACHE_NAME` in `sw.js` to invalidate old caches.
- **API cache is network-first** — stale data acceptable for offline, fresh data preferred.
- **Icons are SVG placeholders** — replace with real PNG icons for production.
- **No push notification backend** — push handler is wired but no server sends pushes yet.
- **Max scale set to 5** — allows pinch zoom while preventing accidental over-zoom.
- **viewport-fit=cover** — enables full-bleed layout on notched phones.
