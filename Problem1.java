
import java.util.Scanner;

public class Problem1 {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter binary data: ");
        String data = sc.next();

        // Validate input
        for (char bit : data.toCharArray()) {
            if (bit != '0' && bit != '1') {
                System.out.println("Invalid binary input!");
                sc.close();
                return;
            }
        }

        int nrzi = -1;
        int ami = 1;
        int diff = 1;

        // 1. Unipolar NRZ
        System.out.print("\nUnipolar NRZ: ");
        for (char bit : data.toCharArray()) {
            System.out.print(bit == '1' ? "+1 " : "0 ");
        }

        // 2. Polar NRZ
        System.out.print("\nPolar NRZ: ");
        for (char bit : data.toCharArray()) {
            System.out.print(bit == '1' ? "+1 " : "-1 ");
        }

        // 3. NRZ Inverted
        System.out.print("\nNRZ Inverted: ");
        for (char bit : data.toCharArray()) {
            if (bit == '1') {
                nrzi = -nrzi;
            }
            System.out.print(nrzi + " ");
        }

        // 4. Bipolar AMI
        System.out.print("\nBipolar AMI: ");
        for (char bit : data.toCharArray()) {
            if (bit == '1') {
                System.out.print(ami + " ");
                ami = -ami;
            } else {
                System.out.print("0 ");
            }
        }

        // 5. Manchester
        System.out.print("\nManchester: ");
        for (char bit : data.toCharArray()) {
            if (bit == '1') {
                System.out.print("-1 +1 ");
            } else {
                System.out.print("+1 -1 ");
            }
        }

        // 6. Differential Manchester
        System.out.print("\nDifferential Manchester: ");
        for (char bit : data.toCharArray()) {

            // Transition at beginning for 0
            if (bit == '0') {
                diff = -diff;
            }

            System.out.print(diff + " ");

            // Mandatory transition in middle
            diff = -diff;

            System.out.print(diff + " ");
        }

        System.out.println();

        sc.close();
    }
}
