# TLS/SSL Configuration for U Hr API Gateway

## Overview
The API gateway can be configured for TLS/SSL encryption to secure all traffic.

## Development (Self-Signed)
1. Run `generate-tls.sh` to create a self-signed cert
2. Set env: `SSL_ENABLED=true`
3. Gateway listens on HTTPS at port 8080

## Production
For production deployments, use one of:

### 1. Kubernetes cert-manager (recommended)
- Install cert-manager
- Create a Certificate resource for `api-gateway` ingress
- Mount the resulting TLS secret as a volume
- Update SSL config paths in `application.yml`

### 2. Let's Encrypt
- Use certbot to obtain certs
- Mount certs via Kubernetes Secret
- Auto-renewal via cert-manager or cron

### 3. Corporate CA
- Generate CSR: `keytool -certreq -alias api-gateway -file request.csr -keystore keystore.p12`
- Submit to corporate CA
- Import signed cert: `keytool -import -trustcacerts -alias api-gateway -file signed.crt -keystore keystore.p12`

## Client Configuration
When TLS is enabled, all clients must use HTTPS:
- Frontend: Update `api.ts` baseURL to `https://api.yourdomain.com/api/v1`
- Mobile apps: Configure SSL pinning
- Internal services: Set `server.ssl.trust-store` if using self-signed certs

## Hardening Applied
- TLS 1.3 and TLS 1.2 only (no SSL 3.0, TLS 1.0, TLS 1.1)
- Strong cipher suites only
- Forward secrecy via ECDHE
- AES-GCM and ChaCha20-Poly1305 encryption
