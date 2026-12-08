
import socket

DATA_POS = [3, 5, 6, 7, 9, 10, 11, 12]
PARITY_POS = [1, 2, 4, 8]


def encode(ch):
    data = format(ord(ch), '08b')

    bits = [0] * 13

    # Insert data bits
    for bit, pos in zip(data, DATA_POS):
        bits[pos] = int(bit)

    # Calculate even parity bits
    for p in PARITY_POS:
        parity = 0

        for i in range(1, 13):
            if i & p and i != p:
                parity ^= bits[i]

        bits[p] = parity

    return ''.join(str(bits[i]) for i in range(1, 13))


message = input("Enter message: ")

codes = [encode(ch) for ch in message]

print("Encoded data:", codes)

# Introduce one error for demonstration
if codes:
    code = list(codes[0])
    code[4] = '1' if code[4] == '0' else '0'
    codes[0] = ''.join(code)

    print("After introducing error:", codes[0])

# Connect to receiver
client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

client.connect(("127.0.0.1", 5000))

payload = ' '.join(codes) + '\n'

client.sendall(payload.encode())

print("Data transmitted successfully!")

client.close()
