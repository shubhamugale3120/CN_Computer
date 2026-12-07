import socket

# Create a UDP socket
sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

sock.bind(("127.0.0.1", 5000))

print("Waiting for UDP packet...")

data, address = sock.recvfrom(1024)

print("Received:", data.decode())
print("Sender:", address)

sock.close()