import socket

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

message = "Hello from UDP peer".encode()

sock.sendto(message, ("127.0.0.1", 5000))

print("UDP packet sent")

sock.close()