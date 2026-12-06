import java.util.Arrays;

/**
 * Immutable record of one sorting run: which algorithm ran, on how many
 * elements, how much work it did and how long it took.
 */
public class SortMetrics {

    private final String algorithmName;
    private final int inputSize;
    private final long comparisons;
    private final long swapsOrShifts;
    private final long executionTimeNanos;
    private final int[] sortedArray;

    public SortMetrics(String algorithmName, int inputSize, long comparisons,
                       long swapsOrShifts, long executionTimeNanos, int[] sortedArray) {
        this.algorithmName = algorithmName;
        this.inputSize = inputSize;
        this.comparisons = comparisons;
        this.swapsOrShifts = swapsOrShifts;
        this.executionTimeNanos = executionTimeNanos;
        // Defensive copy: later changes to the caller's array must not alter this record.
        this.sortedArray = Arrays.copyOf(sortedArray, sortedArray.length);
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public int getInputSize() {
        return inputSize;
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getSwapsOrShifts() {
        return swapsOrShifts;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    /** Returns a copy so that outside code cannot modify the stored result. */
    public int[] getSortedArray() {
        return Arrays.copyOf(sortedArray, sortedArray.length);
    }
}
