import socket

def mod2div(bits, divisor):
    work = list(bits)
    n = len(divisor)
    for i in range(len(bits) - n + 1):
        if work[i] == "1":
            for j in range(n):
                work[i+j] = str(int(work[i+j]) ^ int(divisor[j]))
    return "".join(work[-(n-1):]) if n > 1 else ""

def crc_encode(data, generator):
    padded = data + "0" * (len(generator) - 1)
    return data + mod2div(padded, generator)

def crc_valid(codeword, generator):
    return set(mod2div(codeword, generator)) <= {"0"}

HOST, PORT = "127.0.0.1", 5005
mode = input("sender or receiver? ").strip().lower()

if mode == "sender":
    msg = input("Binary data: ").strip()
    gen = input("Generator bits (e.g. 1101): ").strip()
    frame = crc_encode(msg, gen)
    with socket.socket() as s:
        s.connect((HOST, PORT))
        s.sendall((gen + "|" + frame).encode())
    print("Sent frame:", frame)
elif mode == "receiver":
    with socket.socket() as s:
        s.bind((HOST, PORT)); s.listen(1)
        conn, _ = s.accept()
        with conn:
            packet = conn.recv(4096).decode()
    gen, frame = packet.split("|", 1)
    print("Received:", frame)
    print("CRC valid:", crc_valid(frame, gen))
else:
    print("Choose sender or receiver")
