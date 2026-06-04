#!/usr/bin/env python3
"""
U_hr HRIM - Microservices HR Platform Project Manager
=====================================================
Manages Docker Compose services, health checks, monitoring,
auto-recovery, build pipelines, and deployment workflows.
Version: 2.0.0 - No external dependencies.
"""
from __future__ import annotations
import argparse, ctypes, datetime, http.client, json, logging, os, platform
import re, signal, socket, subprocess, sys, textwrap, threading, time
import urllib.parse
from dataclasses import dataclass, field
from enum import Enum
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple, Union

__version__ = "2.0.0"
__app_name__ = "U_hr HRIM Project Manager"
LOG_DIR = Path("logs")
LOG_DIR.mkdir(exist_ok=True)
LOG_FILE = LOG_DIR / f"pm_{datetime.datetime.now():%Y%m%d_%H%M%S}.log"
COMPOSE_FILE = "docker-compose.yml"
COMPOSE_OVERRIDE = "docker-compose.override.yml"
ENV_FILE = ".env"
ENV_EXAMPLE = ".env.example"
SERVICES: Dict[str, int] = {
    "eureka-server": 8761, "api-gateway": 8080, "auth-service": 8082,
    "employee-service": 8081, "attendance-service": 8083, "leave-service": 8084,
    "payroll-service": 8085, "recruitment-service": 8086, "performance-service": 8087,
    "training-service": 8088, "benefits-service": 8089, "compliance-service": 8090,
    "separation-service": 8091, "analytics-service": 8092, "onboarding-service": 8093,
    "approval-service": 8094, "notification-service": 8095, "web": 3040,
}
INFRASTRUCTURE: Dict[str, int] = {
    "postgres": 5432, "redis": 6379, "kafka": 9092, "zookeeper": 2181,
}
ALL_SERVICES = list(SERVICES.keys())
ALL_INFRA = list(INFRASTRUCTURE.keys())
STARTUP_ORDER = [
    "zookeeper", "kafka", "postgres", "redis", "eureka-server", "api-gateway",
    "auth-service", "employee-service", "attendance-service", "leave-service",
    "payroll-service", "recruitment-service", "performance-service", "training-service",
    "benefits-service", "compliance-service", "separation-service", "analytics-service",
    "onboarding-service", "approval-service", "notification-service", "web",
]
HEALTH_CHECK_RETRIES = 5
HEALTH_CHECK_BASE_DELAY = 2.0
HEALTH_CHECK_TIMEOUT = 5
AUTO_RECOVERY_MAX_ATTEMPTS = 3
AUTO_RECOVERY_BASE_DELAY = 10.0


class ServiceStatus(Enum):
    RUNNING = "running"; STOPPED = "stopped"; STARTING = "starting"
    ERROR = "error"; UNKNOWN = "unknown"; HEALTHY = "healthy"; UNHEALTHY = "unhealthy"

class Color:
    ENABLED = True
    RESET = "\033[0m"; BOLD = "\033[1m"; DIM = "\033[2m"; UNDERLINE = "\033[4m"
    BLACK = "\033[30m"; RED = "\033[31m"; GREEN = "\033[32m"; YELLOW = "\033[33m"
    BLUE = "\033[34m"; MAGENTA = "\033[35m"; CYAN = "\033[36m"; WHITE = "\033[37m"
    BRIGHT_RED = "\033[91m"; BRIGHT_GREEN = "\033[92m"; BRIGHT_YELLOW = "\033[93m"
    BRIGHT_BLUE = "\033[94m"; BRIGHT_MAGENTA = "\033[95m"; BRIGHT_CYAN = "\033[96m"
    BRIGHT_WHITE = "\033[97m"
    BG_RED = "\033[41m"; BG_GREEN = "\033[42m"; BG_YELLOW = "\033[43m"
    BG_BLUE = "\033[44m"; BG_MAGENTA = "\033[45m"; BG_CYAN = "\033[46m"
    @classmethod
    def disable(cls): cls.ENABLED = False
    @classmethod
    def enable(cls): cls.ENABLED = True
    @classmethod
    def strip(cls, text: str) -> str:
        return re.sub(r"\x1b\[[0-9;]*m", "", text)

def cprint(text, color="", end="\n", flush=True):
    import sys as __sys
    try: __sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception: pass
    if Color.ENABLED and color:
        sys.stdout.write(f"{color}{text}{Color.RESET}{end}")
    else:
        sys.stdout.write(f"{text}{end}")
    if flush:
        sys.stdout.flush()

def setup_windows_colors() -> None:
    if platform.system() == "Windows":
        try:
            kernel32 = ctypes.windll.kernel32
            kernel32.SetConsoleMode(kernel32.GetStdHandle(-11), 7)
        except Exception:
            try:
                os.system("color")
            except Exception:
                Color.disable()

def setup_logging(verbose: bool = False) -> logging.Logger:
    _logger = logging.getLogger("hrim_pm")
    _logger.setLevel(logging.DEBUG)
    fh = logging.FileHandler(LOG_FILE, encoding="utf-8")
    fh.setLevel(logging.DEBUG)
    fh.setFormatter(logging.Formatter(
        "%(asctime)s | %(levelname)-8s | %(funcName)-30s | %(message)s",
        datefmt="%Y-%m-%d %H:%M:%S"))
    _logger.addHandler(fh)
    ch = logging.StreamHandler(sys.stdout)
    ch.setLevel(logging.DEBUG if verbose else logging.INFO)
    ch.setFormatter(logging.Formatter("%(message)s"))
    _logger.addHandler(ch)
    return _logger

logger = setup_logging()


_shutdown_event = threading.Event()

def signal_handler(signum, frame):
    cprint("\n\n!  Graceful shutdown initiated...", Color.YELLOW)
    _shutdown_event.set()

signal.signal(signal.SIGINT, signal_handler)
if platform.system() != "Windows":
    signal.signal(signal.SIGTERM, signal_handler)

def is_shutdown_requested() -> bool:
    return _shutdown_event.is_set()

BANNER = r"""
 ╔═══════════════════════════════════════════════════════════════════════════════╗
 ║                                                                               ║
 ║   ██╗   ██╗██╗  ██╗      ██████╗ ██████╗ ███████╗██╗     ██╗                 ║
 ║   ██║   ██║██║  ██║     ██╔════╝██╔═══██╗██╔════╝██║     ██║                 ║
 ║   ██║   ██║███████║     ██║     ██║   ██║███████╗██║     ██║                 ║
 ║   ╚██╗ ██╔╝██╔══██║     ██║     ██║   ██║╚════██║██║     ██║                 ║
 ║    ╚████╔╝ ██║  ██║     ╚██████╗╚██████╔╝███████║███████╗███████╗            ║
 ║     ╚═══╝  ╚═╝  ╚═╝      ╚═════╝ ╚═════╝ ╚══════╝╚══════╝╚══════╝            ║
 ║                                                                               ║
 ║              ███╗   ███╗ █████╗ ██████╗  ██████╗██╗  ██╗                     ║
 ║              ████╗ ████║██╔══██╗██╔══██╗██╔════╝██║  ██║                     ║
 ║              ██╔████╔██║███████║██████╔╝██║     ███████║                     ║
 ║              ██║╚██╔╝██║██╔══██║██╔═══╝ ██║     ██╔══██║                     ║
 ║              ██║ ╚═╝ ██║██║  ██║██║     ╚██████╗██║  ██║                     ║
 ║              ╚═╝     ╚═╝╚═╝  ╚═╝╚═╝      ╚═════╝╚═╝  ╚═╝                     ║
 ║                                                                               ║
 ║           HRIM - Human Resource Information Management Platform               ║
 ║                              v{ver}                                           ║
 ╚═══════════════════════════════════════════════════════════════════════════════╝
""".format(ver=__version__)

def print_banner() -> None:
    lines = BANNER.strip().split("\n")
    for i, line in enumerate(lines):
        if "██╗" in line or "██║" in line or "╚═╝" in line:
            cprint(line, Color.BRIGHT_CYAN)
        elif "HRIM" in line:
            cprint(line, Color.BRIGHT_YELLOW + Color.BOLD)
        elif "Human Resource" in line:
            cprint(line, Color.BRIGHT_GREEN)
        elif __version__ in line:
            cprint(line, Color.BRIGHT_MAGENTA)
        else:
            cprint(line, Color.CYAN)
    print()

@dataclass
class ServiceHealth:
    name: str
    status: ServiceStatus = ServiceStatus.UNKNOWN
    port: int = 0
    response_time_ms: float = 0.0
    last_check: Optional[str] = None
    error_message: Optional[str] = None
    restart_count: int = 0
    def to_dict(self) -> Dict[str, Any]:
        return {"name": self.name, "status": self.status.value, "port": self.port,
                "response_time_ms": self.response_time_ms, "last_check": self.last_check,
                "error_message": self.error_message, "restart_count": self.restart_count}

@dataclass
class ContainerStats:
    name: str
    cpu_percent: float = 0.0
    memory_usage_mb: float = 0.0
    memory_limit_mb: float = 0.0
    memory_percent: float = 0.0
    network_rx_mb: float = 0.0
    network_tx_mb: float = 0.0
    block_read_mb: float = 0.0
    block_write_mb: float = 0.0
    pids: int = 0
    def to_dict(self) -> Dict[str, Any]:
        return {"name": self.name, "cpu_percent": self.cpu_percent,
                "memory_usage_mb": self.memory_usage_mb, "memory_limit_mb": self.memory_limit_mb,
                "memory_percent": self.memory_percent, "network_rx_mb": self.network_rx_mb,
                "network_tx_mb": self.network_tx_mb}

@dataclass
class BuildResult:
    service: str
    success: bool
    duration_seconds: float = 0.0
    image_size: str = ""
    error_message: Optional[str] = None
    def to_dict(self) -> Dict[str, Any]:
        return {"service": self.service, "success": self.success,
                "duration_seconds": self.duration_seconds, "image_size": self.image_size,
                "error_message": self.error_message}


class EnvironmentManager:
    DEFAULT_CONFIGS: Dict[str, str] = {
        "COMPOSE_PROJECT_NAME": "u_hr_hrim", "SPRING_PROFILES_ACTIVE": "dev",
        "POSTGRES_HOST": "postgres", "POSTGRES_PORT": "5432",
        "POSTGRES_DB": "hrim_db", "POSTGRES_USER": "hrim_user",
        "POSTGRES_PASSWORD": "hrim_secure_pass", "REDIS_HOST": "redis",
        "REDIS_PORT": "6379", "KAFKA_BOOTSTRAP_SERVERS": "kafka:9092",
        "ZOOKEEPER_CONNECT": "zookeeper:2181",
        "EUREKA_SERVER_URL": "http://eureka-server:8761/eureka",
        "JWT_SECRET": "hrim-jwt-secret-key-change-in-production",
        "JWT_EXPIRATION": "86400000", "API_GATEWAY_PORT": "8080",
        "LOG_LEVEL": "INFO", "JAVA_OPTS": "-Xms256m -Xmx512m",
        "WEB_PORT": "3040", "NODE_ENV": "development",
        "REACT_APP_API_URL": "http://localhost:8080",
        "NOTIFICATION_EMAIL_HOST": "smtp.gmail.com",
        "NOTIFICATION_EMAIL_PORT": "587", "FILE_STORAGE_PATH": "/data/uploads",
    }

    def __init__(self, project_root: Optional[Path] = None) -> None:
        self.project_root = project_root or Path.cwd()
        self.env_path = self.project_root / ENV_FILE
        self.env_example_path = self.project_root / ENV_EXAMPLE
        self._variables: Dict[str, str] = {}

    def load(self) -> Dict[str, str]:
        self._variables = dict(os.environ)
        if self.env_path.exists():
            logger.info("Loading environment from %s", self.env_path)
            with open(self.env_path, "r", encoding="utf-8") as f:
                for line_num, line in enumerate(f, 1):
                    line = line.strip()
                    if not line or line.startswith("#"):
                        continue
                    if "=" not in line:
                        logger.warning("Malformed line %d: %s", line_num, line)
                        continue
                    key, _, value = line.partition("=")
                    key, value = key.strip(), value.strip()
                    if len(value) >= 2 and value[0] == value[-1] and value[0] in ('"', "'"):
                        value = value[1:-1]
                    self._variables[key] = value
                    os.environ[key] = value
        return self._variables

    def get(self, key: str, default: str = "") -> str:
        return self._variables.get(key, os.environ.get(key, default))

    def set_var(self, key: str, value: str) -> None:
        self._variables[key] = value
        os.environ[key] = value

    def validate(self) -> List[str]:
        required = ["POSTGRES_HOST", "POSTGRES_PORT", "POSTGRES_DB",
                     "POSTGRES_USER", "POSTGRES_PASSWORD", "REDIS_HOST",
                     "REDIS_PORT", "JWT_SECRET"]
        return [k for k in required if not self.get(k)]

    def create_default_env(self) -> bool:
        if self.env_path.exists():
            logger.warning(".env already exists")
            return False
        with open(self.env_path, "w", encoding="utf-8") as f:
            f.write("# U_hr HRIM Platform Configuration\n")
            f.write(f"# Generated: {datetime.datetime.now():%Y-%m-%d %H:%M:%S}\n\n")
            for key, value in self.DEFAULT_CONFIGS.items():
                f.write(f"{key}={value}\n")
        logger.info("Created .env at %s", self.env_path)
        return True

    def create_example_env(self) -> bool:
        with open(self.env_example_path, "w", encoding="utf-8") as f:
            f.write("# U_hr HRIM - Environment Template\n# Copy to .env and modify\n\n")
            for key, value in self.DEFAULT_CONFIGS.items():
                f.write(f"{key}={value}\n")
        return True

    def show_config(self) -> None:
        sensitive = {"JWT_SECRET", "POSTGRES_PASSWORD", "NOTIFICATION_EMAIL_PASSWORD"}
        cprint("\n! Current Configuration:", Color.BOLD + Color.CYAN)
        cprint("-" * 60, Color.DIM)
        for key in sorted(self._variables.keys()):
            if key.startswith(("hrim_", "PYTHON", "PATH")):
                continue
            val = self._variables[key]
            if key in sensitive and val:
                dv = val[:4] + "****" + val[-4:] if len(val) > 8 else "****"
            else:
                dv = val
            cprint(f"  {key}={dv}", Color.WHITE)
        cprint("-" * 60, Color.DIM)


# =============================================================================
# DOCKER / COMPOSE HELPERS
# =============================================================================

def run_compose(args_list, capture=True):
    """Run docker-compose with given args. Returns CompletedProcess or None."""
    cmd = ['docker', 'compose'] + args_list
    try:
        return subprocess.run(cmd, capture_output=capture, text=True, encoding='utf-8', errors='replace', timeout=600)
    except subprocess.TimeoutExpired:
        logger.error('docker compose timeout: %s', cmd)
        return None
    except FileNotFoundError:
        logger.error('docker not found - install Docker Desktop')
        return None
    except Exception as e:
        logger.error('docker compose error: %s', e)
        return None


def docker_ps(all_=False):
    """Return list of container dicts via docker ps."""
    args = ['ps']
    if all_:
        args.append('-a')
    args += ['--format', '{{.ID}}|{{.Names}}|{{.State}}|{{.Status}}|{{.Ports}}']
    result = run_compose(args)
    if not result or result.returncode != 0:
        return []
    containers = []
    for line in result.stdout.strip().split(chr(10)):
        if not line.strip(): continue
        parts = line.split('|', 4)
        if len(parts) >= 3:
            containers.append({'id': parts[0], 'name': parts[1], 'state': parts[2], 'status': parts[3] if len(parts) > 3 else '', 'ports': parts[4] if len(parts) > 4 else ''})
    return containers


def check_docker_available():
    """Return True if docker is installed and daemon running."""
    try:
        r = subprocess.run(['docker', 'info'], capture_output=True, text=True, timeout=10)
        return r.returncode == 0
    except Exception:
        return False


# =============================================================================
# COMMAND IMPLEMENTATIONS
# =============================================================================

def cmd_start(services):
    cprint(chr(10) + '>>> Starting services...' + chr(10), Color.BOLD + Color.CYAN)
    if not check_docker_available():
        cprint('[X] Docker not available. Start Docker Desktop first.', Color.RED)
        return 1
    if not services:
        cprint('Starting full stack (first build may take 20-40 min for all 17 services)...' + chr(10), Color.YELLOW)
        r = run_compose(['up', '-d'])
    else:
        cprint('Starting: ' + ', '.join(services), Color.CYAN)
        r = run_compose(['up', '-d'] + services)
    if r and r.returncode == 0:
        cprint(chr(10) + '[OK] Services started!', Color.GREEN + Color.BOLD)
        cprint('Next: python project_manager.py status', Color.DIM)
        return 0
    cprint(chr(10) + '[X] Failed to start. Check: docker compose logs', Color.RED)
    return 1


def cmd_stop(services):
    cprint(chr(10) + '>>> Stopping services...' + chr(10), Color.BOLD + Color.CYAN)
    if not services:
        r = run_compose(['down'])
    else:
        r = run_compose(['stop'] + services)
    if r and r.returncode == 0:
        cprint('[OK] Services stopped.' + chr(10), Color.GREEN)
        return 0
    cprint('[X] Failed to stop.' + chr(10), Color.RED)
    return 1


def cmd_restart(services):
    cprint(chr(10) + '>>> Restarting services...' + chr(10), Color.BOLD + Color.CYAN)
    cmd_stop(services)
    time.sleep(2)
    return cmd_start(services)


def cmd_status(args):
    cprint(chr(10) + '>>> Service Status' + chr(10), Color.BOLD + Color.CYAN)
    cprint('=' * 80, Color.DIM)
    if not check_docker_available():
        cprint('[X] Docker not available', Color.RED)
        return 1
    containers = docker_ps(all_=True)
    if not containers:
        cprint('No containers running. Start with: python project_manager.py start', Color.YELLOW)
        return 0
    cprint('%-28s %-12s %-30s %s' % ('SERVICE', 'STATE', 'STATUS', 'PORTS'), Color.BOLD)
    cprint('-' * 80, Color.DIM)
    for c in containers:
        name = c['name']
        state = c['state']
        status = c['status'][:30]
        if 'uhr' in name:
            color = Color.GREEN if state == 'running' else (Color.RED if 'Exited' in state else Color.YELLOW)
            cprint('%-28s %-12s %-30s %s' % (name, state, status, c['ports'][:25]), color)
    cprint('=' * 80 + chr(10), Color.DIM)
    return 0


def cmd_logs(args):
    service = args[0] if args else None
    tail = args[1] if len(args) > 1 and args[1].isdigit() else '100'
    cprint(chr(10) + '>>> Logs (last ' + tail + ' lines)' + (' for ' + service if service else '') + chr(10), Color.BOLD + Color.CYAN)
    cmd = ['logs', '--tail', str(tail)]
    if service: cmd.append(service)
    r = run_compose(cmd, capture=False)
    return 0 if r and r.returncode == 0 else 1


def cmd_health(args):
    cprint(chr(10) + '>>> Health Check' + chr(10), Color.BOLD + Color.CYAN)
    cprint('=' * 80, Color.DIM)
    cprint('%-25s %-8s %-12s %s' % ('SERVICE', 'PORT', 'STATUS', 'TIME(ms)'), Color.BOLD)
    cprint('-' * 80, Color.DIM)
    healthy = 0; total = len(SERVICES)
    for name, port in SERVICES.items():
        try:
            start = time.time()
            conn = http.client.HTTPConnection('localhost', port, timeout=2)
            conn.request('GET', '/actuator/health')
            resp = conn.getresponse(); elapsed = (time.time() - start) * 1000
            if resp.status == 200:
                body = resp.read().decode('utf-8', errors='replace')
                status = 'UP' if 'UP' in body[:200] else 'DEGRADED'
                color = Color.GREEN if status == 'UP' else Color.YELLOW
                cprint('%-25s %-8s %-12s %.0f' % (name, port, status, elapsed), color)
                if status == 'UP': healthy += 1
            else:
                cprint('%-25s %-8s %-12s %.0f' % (name, port, 'DOWN', elapsed), Color.RED)
            conn.close()
        except Exception:
            cprint('%-25s %-8s %-12s -' % (name, port, 'UNREACHABLE'), Color.RED)
    cprint('-' * 80, Color.DIM)
    pct = (healthy / total) * 100 if total else 0
    color = Color.GREEN if pct >= 80 else (Color.YELLOW if pct >= 50 else Color.RED)
    cprint('  ' + str(healthy) + '/' + str(total) + ' services healthy (' + str(int(pct)) + '%)', color + Color.BOLD)
    cprint('=' * 80 + chr(10), Color.DIM)
    return 0


def cmd_build(args):
    cprint(chr(10) + '>>> Building Docker images...' + chr(10), Color.BOLD + Color.CYAN)
    if not args:
        cprint('Building all services (may take 20-40 min for first build)...' + chr(10), Color.YELLOW)
        r = run_compose(['build'], capture=False)
    else:
        cprint('Building: ' + ', '.join(args) + chr(10), Color.CYAN)
        r = run_compose(['build'] + args, capture=False)
    return 0 if r and r.returncode == 0 else 1


def cmd_clean(args):
    cprint(chr(10) + '>>> Cleaning Docker resources...' + chr(10), Color.BOLD + Color.CYAN)
    cprint('Removing stopped containers and unused networks. Volumes PRESERVED.' + chr(10), Color.YELLOW)
    cprint('Press Ctrl+C in 5s to cancel...' + chr(10), Color.YELLOW)
    time.sleep(5)
    run_compose(['down', '--remove-orphans'], capture=False)
    cprint(chr(10) + 'Pruning unused Docker resources...' + chr(10), Color.CYAN)
    try: subprocess.run(['docker', 'system', 'prune', '-f'], capture_output=False)
    except Exception as e: cprint('[X] Prune error: ' + str(e) + chr(10), Color.RED)
    cprint('[OK] Cleanup complete.' + chr(10), Color.GREEN)
    return 0


def cmd_setup(args):
    cprint(chr(10) + '>>> Initial Setup' + chr(10), Color.BOLD + Color.CYAN)
    env_mgr = EnvironmentManager()
    if not env_mgr.env_path.exists():
        cprint('Creating .env...', Color.CYAN)
        env_mgr.create_default_env()
        cprint('[OK] .env created' + chr(10), Color.GREEN)
    else:
        cprint('.env exists' + chr(10), Color.YELLOW)
    cprint('Next: python project_manager.py start' + chr(10), Color.GREEN)
    return 0


def cmd_config(args):
    cprint(chr(10) + '>>> Configuration' + chr(10), Color.BOLD + Color.CYAN)
    env_mgr = EnvironmentManager()
    env_mgr.load()
    env_mgr.show_config()
    return 0


def cmd_version(args): print_banner(); return 0


def cmd_list(args):
    cprint(chr(10) + '>>> All Services' + chr(10), Color.BOLD + Color.CYAN)
    cprint('=' * 60, Color.DIM)
    cprint('%-28s %-8s' % ('SERVICE', 'PORT'), Color.BOLD)
    cprint('-' * 60, Color.DIM)
    for name, port in sorted(SERVICES.items()):
        cprint('%-28s %-8s' % (name, port), Color.WHITE)
    cprint(chr(10) + '%-28s %-8s' % ('INFRASTRUCTURE', 'PORT'), Color.BOLD)
    cprint('-' * 60, Color.DIM)
    for name, port in sorted(INFRASTRUCTURE.items()):
        cprint('%-28s %-8s' % (name, port), Color.CYAN)
    cprint('=' * 60 + chr(10), Color.DIM)
    return 0


# =============================================================================
# ARGPARSE SETUP + MAIN
# =============================================================================

def build_parser():
    p = argparse.ArgumentParser(prog='project_manager.py', description=__app_name__ + ' v' + __version__ + ' - Manages all 17 microservices + infrastructure', formatter_class=argparse.RawDescriptionHelpFormatter, epilog='Examples:' + chr(10) + '  python project_manager.py start                     # Start all services' + chr(10) + '  python project_manager.py start postgres pgadmin     # Start only postgres + pgadmin' + chr(10) + '  python project_manager.py stop                       # Stop all' + chr(10) + '  python project_manager.py status                     # Show containers' + chr(10) + '  python project_manager.py health                     # Health check' + chr(10) + '  python project_manager.py logs postgres              # View postgres logs' + chr(10) + '  python project_manager.py build                      # Build all images' + chr(10) + '  python project_manager.py build employee-service     # Build one' + chr(10) + '  python project_manager.py clean                      # Clean up' + chr(10) + '  python project_manager.py list                       # List all services')
    sub = p.add_subparsers(dest='command', metavar='COMMAND')
    sub.required = False
    sub.add_parser('start', help='Start services (all or specified)').add_argument('services', nargs='*', help='Service names to start')
    sub.add_parser('stop', help='Stop services (all or specified)').add_argument('services', nargs='*', help='Service names')
    sub.add_parser('restart', help='Restart services').add_argument('services', nargs='*', help='Service names')
    sub.add_parser('status', aliases=['ps'], help='Show all container status')
    sub.add_parser('health', help='Health check all services via HTTP')
    p_logs = sub.add_parser('logs', help='View service logs')
    p_logs.add_argument('service', nargs='?', help='Service name')
    p_logs.add_argument('tail', nargs='?', default='100', help='Lines (default: 100)')
    sub.add_parser('build', help='Build Docker images').add_argument('services', nargs='*', help='Service names')
    sub.add_parser('clean', help='Clean up Docker resources (keeps volumes)')
    sub.add_parser('setup', help='Initial setup - create .env file')
    sub.add_parser('config', help='Show current configuration')
    sub.add_parser('list', help='List all services and ports')
    sub.add_parser('version', help='Show version banner')
    return p


def main(argv=None):
    setup_windows_colors()
    parser = build_parser()
    args = parser.parse_args(argv)
    if not args.command:
        print_banner()
        parser.print_help()
        return 0
    cmd = args.command
    if cmd == 'start': return cmd_start(getattr(args, 'services', None) or [])
    elif cmd == 'stop': return cmd_stop(getattr(args, 'services', None) or [])
    elif cmd == 'restart': return cmd_restart(getattr(args, 'services', None) or [])
    elif cmd in ('status', 'ps'): return cmd_status([])
    elif cmd == 'health': return cmd_health([])
    elif cmd == 'logs': return cmd_logs([args.service] if args.service else [])
    elif cmd == 'build': return cmd_build(getattr(args, 'services', None) or [])
    elif cmd == 'clean': return cmd_clean([])
    elif cmd == 'setup': return cmd_setup([])
    elif cmd == 'config': return cmd_config([])
    elif cmd == 'list': return cmd_list([])
    elif cmd == 'version': return cmd_version([])
    else: parser.print_help(); return 1


if __name__ == '__main__':
    try:
        sys.exit(main())
    except KeyboardInterrupt:
        cprint(chr(10) + '[X] Interrupted', Color.YELLOW)
        sys.exit(130)
    except Exception as e:
        cprint(chr(10) + '[X] Error: ' + str(e), Color.RED)
        import traceback; traceback.print_exc()
        sys.exit(1)
