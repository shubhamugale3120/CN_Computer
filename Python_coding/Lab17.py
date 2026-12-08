import socket

value = input("Enter hostname or IP: ").strip()
try:
    try:
        socket.inet_aton(value)
        name, aliases, addresses = socket.gethostbyaddr(value)
        print("Reverse DNS hostname:", name)
        print("Aliases:", aliases)
        print("Addresses:", addresses)
    except OSError:
        name, aliases, addresses = socket.gethostbyname_ex(value)
        print("Hostname:", name)
        print("Aliases:", aliases)
        print("IP addresses:", addresses)
except socket.gaierror as e:
    print("DNS lookup failed:", e)
