# Generate TLS/SSL certificates for API Gateway
# For development: self-signed cert
# For production: replace with cert-manager / Let's Encrypt / corporate CA

# Option 1: Self-signed certificate (DEVELOPMENT ONLY)
keytool -genkeypair -alias api-gateway -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore src/main/resources/keystore.p12 \
  -validity 365 -storepass changeit \
  -dname "CN=api-gateway.local, OU=Engineering, O=U Hr, L=Bangalore, ST=KA, C=IN"

# Option 2: Production with Let's Encrypt (using certbot)
# certbot certonly --standalone -d api.yourcompany.com
# Then convert PEM to PKCS12:
# openssl pkcs12 -export -in /etc/letsencrypt/live/api.yourcompany.com/fullchain.pem \
#   -inkey /etc/letsencrypt/live/api.yourcompany.com/privkey.pem \
#   -out keystore.p12 -name api-gateway -CAfile /etc/letsencrypt/live/api.yourcompany.com/chain.pem \
#   -caname root -passout pass:changeit

# Option 3: Production with corporate CA
# 1. Generate CSR: keytool -certreq -alias api-gateway -file request.csr -keystore keystore.p12
# 2. Submit to corporate CA
# 3. Import CA-signed cert: keytool -import -trustcacerts -alias api-gateway -file signed.crt -keystore keystore.p12

# In Kubernetes with cert-manager:
# Add Certificate resource pointing to api-gateway namespace
# Mount the secret as volume at /etc/ssl/certs/
# Update application.yml SSL paths
