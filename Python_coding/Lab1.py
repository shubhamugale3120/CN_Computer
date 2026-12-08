
# Experiment 1: Line Encoding Techniques

def unipolar_nrz(bits):
    return ["+V" if b == "1" else "0V" for b in bits]


def polar_nrz(bits):
    return ["+V" if b == "1" else "-V" for b in bits]


def nrz_i(bits):
    result = []
    level = -1

    for b in bits:
        if b == "1":
            level *= -1

        result.append("+V" if level == 1 else "-V")

    return result


def bipolar_ami(bits):
    result = []
    last = -1

    for b in bits:
        if b == "1":
            last *= -1
            result.append("+V" if last == 1 else "-V")
        else:
            result.append("0V")

    return result


def manchester(bits):
    result = []

    for b in bits:
        if b == "1":
            result.extend(["+V", "-V"])
        else:
            result.extend(["-V", "+V"])

    return result


def differential_manchester(bits):
    result = []
    level = 1

    for b in bits:
        # 0 means transition at beginning
        if b == "0":
            level *= -1

        first_half = "+V" if level == 1 else "-V"

        # Always transition in the middle
        level *= -1

        second_half = "+V" if level == 1 else "-V"

        result.extend([first_half, second_half])

    return result


# Main program
bits = input("Enter binary data: ")

if not bits or any(b not in "01" for b in bits):
    print("Invalid input! Enter only 0 and 1.")
else:
    print("\nInput Data:", bits)

    print("\n1. Unipolar NRZ:")
    print(unipolar_nrz(bits))

    print("\n2. Polar NRZ:")
    print(polar_nrz(bits))

    print("\n3. NRZ-I:")
    print(nrz_i(bits))

    print("\n4. Bipolar AMI:")
    print(bipolar_ami(bits))

    print("\n5. Manchester:")
    print(manchester(bits))

    print("\n6. Differential Manchester:")
    print(differential_manchester(bits))
