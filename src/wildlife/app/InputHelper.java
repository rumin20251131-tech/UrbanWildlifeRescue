
package wildlife.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Safe console input helper preventing crashes from invalid number or menu typing.
 */
public class InputHelper {
    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("  Input cannot be empty. Please try again.");
        }
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("  Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid number. Please enter digits only.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String raw = readLine(prompt + " (Yes/No): ").toLowerCase();
            if (raw.equals("yes") || raw.equals("y")) {
                return true;
            }
            if (raw.equals("no") || raw.equals("n")) {
                return false;
            }
            System.out.println("  Please answer Yes or No.");
        }
    }

    public List<String> readCommaList(String prompt) {
        String raw = readLine(prompt);
        List<String> items = new ArrayList<>();
        if (raw.isEmpty() || raw.equalsIgnoreCase("none")) {
            return items;
        }
        for (String token : raw.split(",")) {
            if (!token.trim().isEmpty()) {
                items.add(token.trim());
            }
        }
        return items;
    }
}
