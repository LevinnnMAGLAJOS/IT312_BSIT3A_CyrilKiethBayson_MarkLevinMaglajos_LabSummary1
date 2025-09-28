import java.util.Arrays;
import java.util.Scanner;

public class cipher {
    public static void main(String[] args) {
        String pt;
        int shift;

        Scanner sc = new Scanner(System.in);

        // Input plaintext with validation and accepts only alphabetic characters
        do {
            System.out.print("Enter the plaintext: ");
            pt = sc.nextLine().replaceAll("\\s+", "").toUpperCase();
        } while (!pt.matches("[A-Z]+")); // only alphabetic characters

        // Input valid 3-digit unique shift key that has validation
        String shiftStr;
        do {
            System.out.print("Enter a 3-digit shift value (digits must be unique): ");
            shiftStr = sc.nextLine().trim();

            if (!shiftStr.matches("\\d{3}")) { // Check exactly 3 digits
                continue;
            }

            shift = Integer.parseInt(shiftStr); // Convert to int after validation

            if (!allUniqueDigits(shift)) { // Check for unique digits
                continue;
            }

            break; // Input is valid

        } while (true);
        // Convert digit of shift key into array of integers
        String keyStr = String.valueOf(shift);
        int[] keyDigits = new int[keyStr.length()];
        for (int i = 0; i < keyStr.length(); i++) {
            keyDigits[i] = Character.getNumericValue(keyStr.charAt(i));
        }

        // Sort digits/shift key for table labels
        int[] sortedDigits = keyDigits.clone();
        Arrays.sort(sortedDigits);

        int cols = keyDigits.length;
        int rows = (int) Math.ceil((double) pt.length() / cols);

        // Fill the table row by rowq
        char[][] table = new char[rows][cols];
        int idx = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (idx < pt.length()) {
                    table[r][c] = pt.charAt(idx++);
                } else {
                    table[r][c] = '_'; // padding for the empty cells of the table 
                }
            }
        }

        // Print the table with sorted labels
        System.out.println("\n*Transposition Table:*");
        for (int digit : sortedDigits) {
            System.out.print(digit + " ");
        }
        System.out.println();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                System.out.print(table[r][c] + " ");
            }
            System.out.println();
        }

        // Read columns in the order of the key digits
        StringBuilder ct = new StringBuilder();
        for (int k = 0; k < keyDigits.length; k++) {
            int digit = keyDigits[k];

            // Find column index of this digit in sortedDigits
            int colIndex = -1;
            for (int i = 0; i < sortedDigits.length; i++) {
                if (sortedDigits[i] == digit) {
                    colIndex = i;
                    break;
                }
            }

            // Append column content
            for (int r = 0; r < rows; r++) {
                ct.append(table[r][colIndex]);
            }
        }

        // Print result
        System.out.println("\nPlainText: " + pt);
        System.out.println("Key: " + shift);
        System.out.println("Ciphertext: " + ct.toString());

        // Ask if user wants decryption
        System.out.println();
        System.out.print("\nDo you want to decrypt the ciphertext? (Y/N): ");
        String choice = sc.nextLine().trim().toUpperCase();

        if (choice.equals("Y")) {
            String decrypted = decrypt(ct.toString(), keyDigits, sortedDigits, rows, cols);
            System.out.println("Decrypted Plaintext: " + decrypted);
        }

        System.out.println();
        System.out.print("Do you want to encrypt another plaintext? (Y/N): "); // ask if the user want to encrypt another plaintext
        choice = sc.nextLine().trim().toUpperCase();
        if (choice.equals("Y")) {
            main(null); // will loop to main method
        } else {
            System.out.println("Thank you! That was a fun encryption/decryption session.");
        }
        sc.close();
    }

    // Separate method for decryption
    private static String decrypt(String ciphertext, int[] keyDigits, int[] sortedDigits, int rows, int cols) {
        char[][] table = new char[rows][cols];
        int idx = 0;

        // Fill table column by column in key order
        for (int k = 0; k < keyDigits.length; k++) {
            int digit = keyDigits[k];

            // Find column index of this digit in sortedDigits
            int colIndex = -1;
            for (int i = 0; i < sortedDigits.length; i++) {
                if (sortedDigits[i] == digit) {
                    colIndex = i;
                    break;
                }
            }

            for (int r = 0; r < rows; r++) {
                table[r][colIndex] = ciphertext.charAt(idx++);
            }
        }

        System.out.println("Encypted Text: " + ciphertext);

        // Print decryption table
        System.out.println("\n*Transposition Table:*");
        for (int digit : sortedDigits) { // label for table
            System.out.print(digit + " ");
        }
        System.out.println();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                System.out.print(table[r][c] + " ");
            }
            System.out.println();
        }

        // Read row by row for plaintext
        StringBuilder pt = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                pt.append(table[r][c]);
            }
        }

        return pt.toString().replaceAll("_", ""); // not include underscores
    }

    // Helper method to check if all digits in a 3-digit number are unique
    private static boolean allUniqueDigits(int num) {
        String s = String.valueOf(num);
        return s.charAt(0) != s.charAt(1) &&
                s.charAt(0) != s.charAt(2) &&
                s.charAt(1) != s.charAt(2);
    }
}
