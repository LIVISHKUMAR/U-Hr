import http.client
import socket
import sys

target = sys.argv[1] if len(sys.argv) > 1 else "all"

checks = {
    "web": ("Web Frontend", 3040, "/"),
    "pgadmin": ("pgAdmin", 5050, "/"),
    "eureka": ("Eureka Server", 8761, "/"),
    "gateway": ("API Gateway", 8080, "/actuator/health"),
    "auth": ("Auth Service", 8082, "/actuator/health"),
    "employee": ("Employee Service", 8081, "/actuator/health"),
}

to_check = [checks[target]] if target in checks else checks.values()

for name, port, path in to_check:
    try:
        conn = http.client.HTTPConnection("127.0.0.1", port, timeout=20)
        conn.request("GET", path)
        resp = conn.getresponse()
        body = resp.read().decode("utf-8", "ignore")[:500]
        status_str = f"[{'OK' if resp.status < 500 else 'ERR'}] {name} (:{port}{path}) -> {resp.status} {resp.reason}"
        print(status_str)
        if body:
            print(f"     {body[:300].strip()}")
        conn.close()
    except socket.timeout:
        print(f"[TO] {name} (:{port}) -> TIMEOUT after 20s")
    except ConnectionRefusedError:
        print(f"[RF] {name} (:{port}) -> CONNECTION REFUSED")
    except Exception as e:
        print(f"[!!] {name} (:{port}) -> {type(e).__name__}: {e}")

import http.client
import socket

services = [
    ("Web Frontend", 3040, "/"),
    ("pgAdmin", 5050, "/"),
    ("Eureka Server", 8761, "/"),
    ("API Gateway", 8080, "/actuator/health"),
    ("Auth Service", 8082, "/actuator/health"),
    ("Employee Service", 8081, "/actuator/health"),
]

for name, port, path in services:
    try:
        conn = http.client.HTTPConnection("127.0.0.1", port, timeout=15)
        conn.request("GET", path)
        resp = conn.getresponse()
        body = resp.read().decode("utf-8", "ignore")[:300]
        status_str = f"[{'OK' if resp.status < 500 else 'ERR'}] {name} (:{port}{path}) -> {resp.status} {resp.reason}"
        print(status_str)
        if body:
            print(f"     {body[:200].strip()}")
        conn.close()
    except socket.timeout:
        print(f"[TO] {name} (:{port}) -> TIMEOUT after 15s")
    except ConnectionRefusedError:
        print(f"[RF] {name} (:{port}) -> CONNECTION REFUSED")
    except Exception as e:
        print(f"[!!] {name} (:{port}) -> {type(e).__name__}: {e}")

