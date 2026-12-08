
import socket

DATA_POS = [3, 5, 6, 7, 9, 10, 11, 12]
PARITY_POS = [1, 2, 4, 8]


def decode(code):
    bits = [0] + [int(x) for x in code]

    # Calculate error position (syndrome)
    error_pos = 0

    for p in PARITY_POS:
        parity = 0

        for i in range(1, 13):
            if i & p:
                parity ^= bits[i]

        if parity:
            error_pos += p

    # Correct the error
    if 1 <= error_pos <= 12:
        print("Error at position:", error_pos)
        bits[error_pos] ^= 1
        print("Error corrected!")

    # Extract original 8 data bits
    data = ''.join(str(bits[i]) for i in DATA_POS)

    return chr(int(data, 2))


server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

server.bind(("0.0.0.0", 5000))
server.listen(1)

print("Receiver waiting for sender...")

conn, addr = server.accept()
print("Connected to:", addr)

received = b""

while not received.endswith(b"\n"):
    part = conn.recv(4096)
    if not part:
        break
    received += part

payload = received.decode().strip()

message = ""

for code in payload.split():
    message += decode(code)

print("Original message:", message)

conn.close()
server.close()
