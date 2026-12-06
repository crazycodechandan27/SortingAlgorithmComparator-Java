import java.util.Random;

/**
 * Static helper methods for working with int arrays
 * (random generation, checking, and formatting for display).
 */
public final class ArrayUtil {

    /** Largest array allowed for random generation / benchmarking (protects memory and run time). */
    public static final int MAX_ARRAY_SIZE = 50_000;
    /** Largest array a user may type in by hand. */
    public static final int MAX_MANUAL_SIZE = 1_000;
    /** Random values must lie between -RANDOM_LIMIT and +RANDOM_LIMIT. */
    public static final int RANDOM_LIMIT = 1_000_000;

    private static final int DEFAULT_DISPLAY_LIMIT = 20;

    private ArrayUtil() {
        // Utility class: no objects should be created.
    }

    /** Generates 'size' random integers in the range [min, max] using the given Random. */
    public static int[] generateRandomArray(int size, int min, int max, Random random) {
        if (size < 1 || size > MAX_ARRAY_SIZE) {
            throw new IllegalArgumentException("Size must be between 1 and " + MAX_ARRAY_SIZE + ".");
        }
        if (min > max) {
            throw new IllegalArgumentException("Minimum value cannot be greater than the maximum value.");
        }
        long bound = (long) max - min + 1;
        if (bound > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("The value range is too large.");
        }
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = min + random.nextInt((int) bound);
        }
        return array;
    }

    /** Overloaded version that creates its own Random object. */
    public static int[] generateRandomArray(int size, int min, int max) {
        return generateRandomArray(size, min, max, new Random());
    }

    /** True if every element is less than or equal to the one after it. */
    public static boolean isSortedAscending(int[] array) {
        for (int i = 1; i < array.length; i++) {
            if (array[i - 1] > array[i]) {
                return false;
            }
        }
        return true;
    }

    /** Sum of all elements (used as a quick check that no element was lost or changed). */
    public static long sum(int[] array) {
        long total = 0;
        for (int value : array) {
            total += value;
        }
        return total;
    }

    /** Formats an array as text, showing at most 20 elements. */
    public static String format(int[] array) {
        return format(array, DEFAULT_DISPLAY_LIMIT);
    }

    /** Formats an array as text, showing at most 'limit' elements. */
    public static String format(int[] array, int limit) {
        if (array == null) {
            return "(no array)";
        }
        StringBuilder text = new StringBuilder("[");
        int shown = Math.min(array.length, limit);
        for (int i = 0; i < shown; i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(array[i]);
        }
        if (array.length > shown) {
            text.append(", ... (").append(array.length - shown).append(" more)");
        }
        text.append("]");
        return text.toString();
    }
}
