import socket

ports = [3040, 5050, 8080, 8761, 8081, 8082]
for port in ports:
    s = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    s.settimeout(2)
    r = s.connect_ex(('127.0.0.1', port))
    print(f"127.0.0.1:{port} -> {'OPEN' if r==0 else 'CLOSED'}")
    s.close()
