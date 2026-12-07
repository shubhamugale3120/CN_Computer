
public class HammingUtil {

    // Hamming (11,7) encoding
    public static String encode(char ch) {

        if (ch > 127) {
            throw new IllegalArgumentException(
                "Only 7-bit ASCII characters are supported."
            );
        }

        int[] bits = new int[12]; // Positions 1 to 11

        // Convert character into 7-bit binary
        int ascii = (int) ch;

        // Place data bits at positions 3,5,6,7,9,10,11
        int[] dataPositions = {3, 5, 6, 7, 9, 10, 11};

        for (int i = 0; i < 7; i++) {
            bits[dataPositions[i]] = (ascii >> (6 - i)) & 1;
        }

        // Calculate even parity bits: 1, 2, 4, 8
        int[] parityPositions = {1, 2, 4, 8};

        for (int p : parityPositions) {
            int parity = 0;

            for (int i = 1; i <= 11; i++) {
                if ((i & p) != 0 && i != p) {
                    parity ^= bits[i];
                }
            }

            bits[p] = parity;
        }

        return toBitString(bits);
    }

    // Hamming decoding and single-bit error correction
    public static String decode(String received) {

        if (received.length() != 11 ||
            !received.matches("[01]{11}")) {
            throw new IllegalArgumentException(
                "Invalid Hamming block."
            );
        }

        int[] bits = new int[12];

        for (int i = 1; i <= 11; i++) {
            bits[i] = received.charAt(i - 1) - '0';
        }

        // Calculate syndrome
        int syndrome = 0;

        int[] parityPositions = {1, 2, 4, 8};

        for (int p : parityPositions) {
            int parity = 0;

            for (int i = 1; i <= 11; i++) {
                if ((i & p) != 0) {
                    parity ^= bits[i];
                }
            }

            if (parity != 0) {
                syndrome += p;
            }
        }

        // Correct the erroneous bit
        if (syndrome >= 1 && syndrome <= 11) {
            bits[syndrome] ^= 1;
            System.out.println(
                "Error detected at position: " + syndrome
            );
            System.out.println("Corrected block: " +
                               toBitString(bits));
        } else {
            System.out.println("No single-bit error detected.");
        }

        // Extract original 7 data bits
        int[] dataPositions = {3, 5, 6, 7, 9, 10, 11};

        int ascii = 0;

        for (int pos : dataPositions) {
            ascii = (ascii << 1) | bits[pos];
        }

        return Character.toString((char) ascii);
    }

    // Convert positions 1-11 into a string
    private static String toBitString(int[] bits) {

        StringBuilder result = new StringBuilder();

        for (int i = 1; i <= 11; i++) {
            result.append(bits[i]);
        }

        return result.toString();
    }
}
