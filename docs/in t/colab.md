End-to-End Guide: Run U HR HRIM in Google Colab
Constraint Overview
Resource	Colab Free Tier	Requirement
RAM	~12 GB	17 Spring Boot services need ~8-10 GB total
Disk	~80 GB	~2 GB code + ~1 GB per service JAR = ~20 GB
CPU	2 cores	Sufficient (services start sequentially)
Runtime	~12 hours max	Ephemeral — data lost on disconnect
Recommendation: Run 8-10 core services instead of all 17 to stay within RAM. Skip: benefits, compliance, separation, onboarding, approval, notification, performance.
Step 1: Mount Google Drive (for persistence)
from google.colab import drive
drive.mount('/content/drive')

# Create a working directory
!mkdir -p /content/drive/MyDrive/uhr-project
%cd /content/drive/MyDrive/uhr-project
Step 2: Clone the Repository
# If the project is in a Git repo:
!git clone https://github.com/YOUR_USERNAME/U_hr.git .

# OR upload a zip to Google Drive and extract:
!unzip /content/drive/MyDrive/U_hr.zip -d .
Step 3: Install System Dependencies
# Update package lists
!apt-get update -qq

# Install PostgreSQL 15, Redis, OpenJDK 21, Maven, Node.js 20, npm
!apt-get install -y -qq postgresql postgresql-contrib redis-server openjdk-21-jdk-headless maven curl git

# Install Node.js 20 (via NodeSource)
!curl -fsSL https://deb.nodesource.com/setup_20.x | bash -
!apt-get install -y -qq nodejs

# Verify installations
!java --version
!mvn --version
!node --version
!psql --version
!redis-server --version
Step 4: Start PostgreSQL & Redis
# Start PostgreSQL (Colab runs as root, need to start service)
!service postgresql start

# Create database and user
!su - postgres -c "psql -c \"CREATE USER uhr WITH PASSWORD 'uhr_pass' SUPERUSER;\""
!su - postgres -c "psql -c \"CREATE DATABASE uhr_main OWNER uhr;\""
!su - postgres -c "psql -c \"GRANT ALL PRIVILEGES ON DATABASE uhr_main TO uhr;\""

# Start Redis
!redis-server --daemonize yes --port 6379

# Verify
!su - postgres -c "psql -c '\\l' | grep uhr"
!redis-cli ping
Step 5: Set Environment Variables
import os

os.environ['POSTGRES_HOST'] = 'localhost'
os.environ['POSTGRES_PORT'] = '5432'
os.environ['POSTGRES_DB'] = 'uhr_main'
os.environ['POSTGRES_USER'] = 'uhr'
os.environ['POSTGRES_PASSWORD'] = 'uhr_pass'
os.environ['JWT_SECRET'] = 'uhr-dev-jwt-secret-key-that-is-long-enough-for-hs512-algorithm-2024'
os.environ['ADMIN_USERNAME'] = 'admin@uhr'
os.environ['ADMIN_PASSWORD'] = 'admin123'
os.environ['ADMIN_EMAIL'] = 'admin@uhr.com'
os.environ['ADMIN_FULLNAME'] = 'HR Admin'
os.environ['REDIS_HOST'] = 'localhost'
os.environ['REDIS_PORT'] = '6379'
os.environ['JAVA_OPTS'] = '-Xms256m -Xmx512m'
os.environ['SPRING_PROFILES_ACTIVE'] = 'default'

# Write .env file for services that read it
env_content = f"""
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=uhr_main
POSTGRES_USER=uhr
POSTGRES_PASSWORD=uhr_pass
JWT_SECRET={os.environ['JWT_SECRET']}
ADMIN_USERNAME=admin@uhr
ADMIN_PASSWORD=admin123
ADMIN_EMAIL=admin@uhr.com
ADMIN_FULLNAME=HR Admin
REDIS_HOST=localhost
REDIS_PORT=6379
"""
with open('.env', 'w') as f:
    f.write(env_content)
Step 6: Build All Services (Maven)
%%bash
# Build each service (skip tests for speed)
SERVICES=(
  eureka-server
  auth-service
  api-gateway
  employee-service
  attendance-service
  leave-service
  payroll-service
  recruitment-service
  performance-service
  training-service
  benefits-service
  compliance-service
  separation-service
  analytics-service
  onboarding-service
  approval-service
  notification-service
)

for svc in "${SERVICES[@]}"; do
  echo "=== Building $svc ==="
  cd /content/drive/MyDrive/uhr-project/services/$svc
  mvn clean package -DskipTests -q 2>&1 | tail -5
  if [ $? -eq 0 ]; then
    echo "  ✅ OK"
  else
    echo "  ❌ FAILED"
  fi
done

echo "=== Build complete ==="
Build time: ~3-5 min per service = ~60-90 min total for all 17. First run downloads dependencies.
Step 7: Start Services (Core Only — Recommended)
%%bash
# Create logs directory
mkdir -p /content/drive/MyDrive/uhr-project/logs

# Function to start a service
start_service() {
  local name=$1
  local port=$2
  local jar_path=$3
  
  echo "Starting $name on port $port..."
  nohup java -Xms256m -Xmx512m \
    -Dserver.port=$port \
    -Dspring.datasource.url=jdbc:postgresql://localhost:5432/uhr_main \
    -Dspring.datasource.username=uhr \
    -Dspring.datasource.password=uhr_pass \
    -Djwt.secret="$JWT_SECRET" \
    -Dredis.host=localhost \
    -Dredis.port=6379 \
    -jar $jar_path \
    > /content/drive/MyDrive/uhr-project/logs/${name}.log 2>&1 &
  
  echo "  PID: $!"
}

# ===== PHASE 1: Infrastructure =====
echo "--- Phase 1: Eureka Server ---"
start_service "eureka-server" 8761 \
  "/content/drive/MyDrive/uhr-project/services/eureka-server/target/eureka-server-1.0.0.jar"

# Wait for Eureka to start
echo "Waiting for Eureka..."
sleep 30

# ===== PHASE 2: Auth + Gateway =====
echo "--- Phase 2: Auth Service + API Gateway ---"
start_service "auth-service" 8082 \
  "/content/drive/MyDrive/uhr-project/services/auth-service/target/auth-service-1.0.0.jar"

sleep 15

start_service "api-gateway" 8080 \
  "/content/drive/MyDrive/uhr-project/services/api-gateway/target/api-gateway-1.0.0.jar"

sleep 10

# ===== PHASE 3: Core Services =====
echo "--- Phase 3: Core Services ---"
start_service "employee-service" 8081 \
  "/content/drive/MyDrive/uhr-project/services/employee-service/target/employee-service-1.0.0.jar"

start_service "attendance-service" 8083 \
  "/content/drive/MyDrive/uhr-project/services/attendance-service/target/attendance-service-1.0.0.jar"

start_service "leave-service" 8084 \
  "/content/drive/MyDrive/uhr-project/services/leave-service/target/leave-service-1.0.0.jar"

start_service "payroll-service" 8085 \
  "/content/drive/MyDrive/uhr-project/services/payroll-service/target/payroll-service-1.0.0.jar"

start_service "recruitment-service" 8086 \
  "/content/drive/MyDrive/uhr-project/services/recruitment-service/target/recruitment-service-1.0.0.jar"

start_service "training-service" 8088 \
  "/content/drive/MyDrive/uhr-project/services/training-service/target/training-service-1.0.0.jar"

start_service "analytics-service" 8092 \
  "/content/drive/MyDrive/uhr-project/services/analytics-service/target/analytics-service-1.0.0.jar"

echo ""
echo "=== All core services started ==="
echo "Waiting 60s for all services to register with Eureka..."
sleep 60
Step 8: Verify Services Are Running
# Check all Java processes
!ps aux | grep java | grep -v grep | wc -l

# Check each service health endpoint
%%bash
echo "=== Service Health Checks ==="
for port in 8761 8082 8080 8081 8083 8084 8085 8086 8088 8092; do
  status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:$port/actuator/health 2>/dev/null)
  if [ "$status" = "200" ]; then
    echo "  Port $port: ✅ UP (HTTP $status)"
  else
    echo "  Port $port: ❌ DOWN (HTTP $status)"
  fi
done

# Check Eureka registered services
echo ""
echo "=== Eureka Registered Services ==="
curl -s http://localhost:8761/eureka/apps | grep -oP '<app>\K[^<]+' | sort
Step 9: Access the Application
# The API Gateway is at localhost:8080
# To access from your local browser, use Colab's port forwarding:

from google.colab import output
output.eval_js('''
  const url = "http://localhost:8080";
  const a = document.createElement("a");
  a.href = url;
  a.target = "_blank";
  a.textContent = "🔗 Open API Gateway (http://localhost:8080)";
  document.body.appendChild(a);
''')

# Or use ngrok for a public URL:
!pip install pyngrok -q
!ngrok config add-authtoken YOUR_NGROK_TOKEN  # Get free token at ngrok.com
!ngrok http 8080 &

import time
time.sleep(3)
!curl -s http://localhost:4040/api/tunnels | python3 -c "import sys,json; print(json.load(sys.stdin)['tunnels'][0]['public_url'])"
Step 10: Run the Frontend (Optional)
%%bash
cd /content/drive/MyDrive/uhr-project

# Build design system first
cd packages/design-system
npm install
npm run build

# Install and start web frontend
cd ../web
npm install

# Update vite.config.ts proxy to point to localhost
sed -i 's|http://api-gateway:8080|http://localhost:8080|g' vite.config.ts
sed -i 's|http://auth-service:8082|http://localhost:8082|g' vite.config.ts

# Start dev server
npm run dev -- --host 0.0.0.0 &
Frontend will be at http://localhost:5173 (Vite default).
Step 11: Initialize the Database
# The schema loads automatically via Docker entrypoint,
# but since we're running natively, apply it manually:
!su - postgres -c "psql -d uhr_main -f /content/drive/MyDrive/uhr-project/database/schema.sql"

# Verify tables created
!su - postgres -c "psql -d uhr_main -c '\\dt' | head -30"
Quick-Start Script (Copy-Paste All at Once)
%%bash
set -e

echo "========================================="
echo "  U HR HRIM - Google Colab Quick Start"
echo "========================================="

# 1. Install dependencies
echo "[1/7] Installing system dependencies..."
apt-get update -qq > /dev/null 2>&1
apt-get install -y -qq postgresql postgresql-contrib redis-server openjdk-21-jdk-headless maven curl > /dev/null 2>&1
curl -fsSL https://deb.nodesource.com/setup_20.x | bash - > /dev/null 2>&1
apt-get install -y -qq nodejs > /dev/null 2>&1
echo "  ✅ Dependencies installed"

# 2. Start PostgreSQL
echo "[2/7] Starting PostgreSQL..."
service postgresql start
su - postgres -c "psql -c \"CREATE USER uhr WITH PASSWORD 'uhr_pass' SUPERUSER;\"" > /dev/null 2>&1
su - postgres -c "psql -c \"CREATE DATABASE uhr_main OWNER uhr;\"" > /dev/null 2>&1
echo "  ✅ PostgreSQL ready"

# 3. Start Redis
echo "[3/7] Starting Redis..."
redis-server --daemonize yes --port 6379 > /dev/null 2>&1
echo "  ✅ Redis ready"

# 4. Apply schema
echo "[4/7] Applying database schema..."
su - postgres -c "psql -d uhr_main -f database/schema.sql" > /dev/null 2>&1
echo "  ✅ Schema applied"

# 5. Build core services only
echo "[5/7] Building core services (this takes ~10 min)..."
CORE_SERVICES="eureka-server auth-service api-gateway employee-service attendance-service leave-service payroll-service"
for svc in $CORE_SERVICES; do
  echo "  Building $svc..."
  cd services/$svc && mvn clean package -DskipTests -q 2>&1 | tail -1
  cd /content/drive/MyDrive/uhr-project
done
echo "  ✅ Core services built"

# 6. Start services
echo "[6/7] Starting services..."
export JWT_SECRET="uhr-dev-jwt-secret-key-that-is-long-enough-for-hs512-algorithm-2024"
export POSTGRES_HOST="localhost"
export POSTGRES_USER="uhr"
export POSTGRES_PASSWORD="uhr_pass"
export REDIS_HOST="localhost"

start_svc() {
  nohup java -Xms256m -Xmx512m \
    -Dserver.port=$2 \
    -Dspring.datasource.url=jdbc:postgresql://localhost:5432/uhr_main \
    -Dspring.datasource.username=uhr \
    -Dspring.datasource.password=uhr_pass \
    -Djwt.secret="$JWT_SECRET" \
    -jar $1 > logs/${3:-svc}.log 2>&1 &
  echo "    $3 started (PID $!)"
}

mkdir -p logs
start_svc services/eureka-server/target/eureka-server-1.0.0.jar 8761 "eureka-server"
sleep 25
start_svc services/auth-service/target/auth-service-1.0.0.jar 8082 "auth-service"
sleep 10
start_svc services/api-gateway/target/api-gateway-1.0.0.jar 8080 "api-gateway"
sleep 5
start_svc services/employee-service/target/employee-service-1.0.0.jar 8081 "employee-service"
start_svc services/attendance-service/target/attendance-service-1.0.0.jar 8083 "attendance-service"
start_svc services/leave-service/target/leave-service-1.0.0.jar 8084 "leave-service"
start_svc services/payroll-service/target/payroll-service-1.0.0.jar 8085 "payroll-service"

echo "  ✅ Services starting..."
sleep 45

# 7. Verify
echo "[7/7] Verifying..."
for port in 8761 8082 8080 8081 8083 8084 8085; do
  status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:$port/actuator/health 2>/dev/null)
  name=""
  case $port in
    8761) name="Eureka Server" ;;
    8082) name="Auth Service" ;;
    8080) name="API Gateway" ;;
    8081) name="Employee Service" ;;
    8083) name="Attendance Service" ;;
    8084) name="Leave Service" ;;
    8085) name="Payroll Service" ;;
  esac
  if [ "$status" = "200" ]; then
    echo "  ✅ $name (port $port)"
  else
    echo "  ⏳ $name (port $port) - still starting..."
  fi
done

echo ""
echo "========================================="
echo "  U HR HRIM is running!"
echo "  API Gateway: http://localhost:8080"
echo "  Eureka:      http://localhost:8761"
echo "  Login:       admin@uhr / admin123"
echo "========================================="
RAM Management Tips
# Monitor memory usage
!free -h
!ps aux --sort=-%mem | head -15

# Kill a service if RAM is low
!kill $(pgrep -f "employee-service")  # example

# Check total Java memory usage
!ps aux | grep java | awk '{sum += $6} END {print sum/1024 " MB total Java RAM"}'
Troubleshooting
Issue	Fix
OutOfMemoryError	Reduce -Xmx to 384m or kill unused services
Service won't start	Check logs/<service>.log for errors
Port already in use	lsof -i :PORT then kill PID
PostgreSQL auth failed	su - postgres -c "psql -c \"ALTER USER uhr PASSWORD 'uhr_pass';\""
Eureka not registering	Wait 30s, check logs/eureka-server.log
Schema not applied	su - postgres -c "psql -d uhr_main -f database/schema.sql"
Frontend can't reach API	Ensure vite.config.ts proxies to localhost, not Docker hostnames
Which Services to Run?
Priority	Services
Must	eureka-server, auth-service, api-gateway
High	employee-service
Medium	attendance, leave, payroll
Low	recruitment, training, analytics
Skip	benefits, compliance, separation, onboarding, approval, notification, performance
Minimum viable: 7 services (~4.5 GB RAM) — eureka, auth, gateway, employee, attendance, leave, payroll.
Full demo: 10 services (~6.5 GB RAM) — add recruitment, training, analytics.