import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Reads and validates console input. Every method keeps asking until the
 * user gives valid input, so ordinary typing mistakes never crash the program.
 */
public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Prints the prompt and reads one trimmed line. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input stream closed.");
        }
        return scanner.nextLine().trim();
    }

    /** Reads a menu choice; returns -1 if the text is not a whole number. */
    public int readMenuChoice(String prompt) {
        String line = readLine(prompt);
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Reads a whole number between min and max (inclusive). */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                System.out.println("  Invalid input: nothing was entered.");
                continue;
            }
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("  Invalid input: enter a number between " + min + " and " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input: \"" + line + "\" is not a whole number.");
            }
        }
    }

    /** Reads exactly 'expectedCount' integers typed on one line (separated by spaces or commas). */
    public int[] readIntegers(int expectedCount) {
        while (true) {
            String line = readLine("Enter " + expectedCount + " integer(s) separated by spaces: ");
            if (line.isEmpty()) {
                System.out.println("  Invalid input: nothing was entered.");
                continue;
            }
            String[] tokens = line.split("[\\s,]+");
            if (tokens.length != expectedCount) {
                System.out.println("  Expected " + expectedCount + " value(s) but received "
                        + tokens.length + ". Please try again.");
                continue;
            }
            int[] values = new int[expectedCount];
            boolean valid = true;
            for (int i = 0; i < expectedCount; i++) {
                try {
                    values[i] = Integer.parseInt(tokens[i]);
                } catch (NumberFormatException e) {
                    System.out.println("  \"" + tokens[i] + "\" is not a valid integer. Please try again.");
                    valid = false;
                    break;
                }
            }
            if (valid) {
                return values;
            }
        }
    }

    /** Asks a yes/no question; returns true for yes. */
    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt).toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("  Invalid input: please answer y or n.");
        }
    }

    /** Lets the user accept a default value range or type their own; returns {min, max}. */
    public int[] readValueRange(int defaultMin, int defaultMax) {
        boolean useDefault = readYesNo("Use the default value range (" + defaultMin + " to "
                + defaultMax + ")? (y/n): ");
        if (useDefault) {
            return new int[]{defaultMin, defaultMax};
        }
        int limit = ArrayUtil.RANDOM_LIMIT;
        int min = readInt("Enter the minimum value (" + -limit + " to " + limit + "): ", -limit, limit);
        // The maximum must not be smaller than the minimum, so min is the lower bound here.
        int max = readInt("Enter the maximum value (" + min + " to " + limit + "): ", min, limit);
        return new int[]{min, max};
    }

    /** Reads a list of input sizes for benchmarking; duplicates are ignored. */
    public int[] readSizeList(int maxSize, int maxCount) {
        while (true) {
            String line = readLine("Enter sizes separated by spaces or commas (up to " + maxCount
                    + " sizes, each 1-" + maxSize + "): ");
            if (line.isEmpty()) {
                System.out.println("  Invalid input: nothing was entered.");
                continue;
            }
            String[] tokens = line.split("[\\s,]+");
            if (tokens.length > maxCount) {
                System.out.println("  Too many sizes: enter at most " + maxCount + ".");
                continue;
            }
            List<Integer> sizes = new ArrayList<>();
            boolean valid = true;
            for (String token : tokens) {
                try {
                    int size = Integer.parseInt(token);
                    if (size < 1 || size > maxSize) {
                        System.out.println("  Size " + size + " is out of range (1-" + maxSize + ").");
                        valid = false;
                        break;
                    }
                    if (!sizes.contains(size)) {
                        sizes.add(size);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("  \"" + token + "\" is not a valid size.");
                    valid = false;
                    break;
                }
            }
            if (valid) {
                int[] result = new int[sizes.size()];
                for (int i = 0; i < result.length; i++) {
                    result[i] = sizes.get(i);
                }
                return result;
            }
        }
    }
}
