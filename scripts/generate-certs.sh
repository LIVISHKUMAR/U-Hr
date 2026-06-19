#!/usr/bin/env bash
# generate-certs.sh — Generate self-signed TLS certificates for development.
# Run from the project root: bash scripts/generate-certs.sh
set -euo pipefail

CERT_DIR="$(cd "$(dirname "$0")/.." && pwd)/certs"
DAYS=365
SUBJECT="/C=US/ST=Dev/L=Dev/O=UHR/CN=localhost"

mkdir -p "$CERT_DIR"

if [ -f "$CERT_DIR/uhr.p12" ] && [ -f "$CERT_DIR/ca.crt" ]; then
  echo "Certificates already exist in $CERT_DIR. Remove them to regenerate."
  exit 0
fi

echo "==> Generating CA key and certificate..."
openssl genrsa -out "$CERT_DIR/ca.key" 2048 2>/dev/null
openssl req -x509 -new -nodes -key "$CERT_DIR/ca.key" -sha256 -days "$DAYS" \
  -out "$CERT_DIR/ca.crt" -subj "$SUBJECT/CA" 2>/dev/null

echo "==> Generating server key and CSR..."
openssl genrsa -out "$CERT_DIR/server.key" 2048 2>/dev/null
openssl req -new -key "$CERT_DIR/server.key" -out "$CERT_DIR/server.csr" \
  -subj "$SUBJECT" 2>/dev/null

echo "==> Signing server certificate with CA..."
cat > "$CERT_DIR/server.ext" <<EOF
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage=digitalSignature,keyEncipherment
extendedKeyUsage=serverAuth
subjectAltName=DNS:localhost,IP:127.0.0.1
EOF
openssl x509 -req -in "$CERT_DIR/server.csr" -CA "$CERT_DIR/ca.crt" -CAkey "$CERT_DIR/ca.key" \
  -CAcreateserial -out "$CERT_DIR/server.crt" -days "$DAYS" -sha256 \
  -extfile "$CERT_DIR/server.ext" 2>/dev/null

echo "==> Creating PKCS12 keystore for Spring Boot..."
openssl pkcs12 -export -in "$CERT_DIR/server.crt" -inkey "$CERT_DIR/server.key" \
  -certfile "$CERT_DIR/ca.crt" -out "$CERT_DIR/uhr.p12" \
  -name "api-gateway" -passout pass:changeit 2>/dev/null

echo "==> Cleaning up temporary files..."
rm -f "$CERT_DIR/server.csr" "$CERT_DIR/server.ext" "$CERT_DIR/ca.srl"

echo "==> TLS certificates generated in $CERT_DIR:"
echo "    ca.crt          — CA certificate (import into browser trust store)"
echo "    server.crt      — Server certificate"
echo "    server.key      — Server private key"
echo "    uhr.p12         — PKCS12 keystore (for Spring Boot)"
echo ""
echo "To enable HTTPS, run with: docker compose -f docker-compose.yml -f docker-compose.tls.yml up"
