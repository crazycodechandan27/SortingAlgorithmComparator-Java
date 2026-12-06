import java.util.Arrays;

/**
 * Abstract parent of all sorting algorithms.
 *
 * It defines the COMMON STRUCTURE (copy the array, reset counters, start the
 * timer, sort, stop the timer, build the result) once, while each subclass
 * supplies only its own sorting logic by overriding performSort().
 * This is the "template method" idea: the steps are fixed, one step varies.
 */
public abstract class SortingAlgorithm implements PerformanceTrackable {

    private final String algorithmName;
    private long comparisonCount;
    private long swapOrShiftCount;
    private long executionTimeNanos;

    /** Constructor: every algorithm must be given a name. */
    protected SortingAlgorithm(String algorithmName) {
        this.algorithmName = algorithmName;   // counters start at 0 automatically
    }

    // ---------- Methods every subclass MUST override (abstraction) ----------

    /** Sorts the given array IN PLACE in ascending order. */
    protected abstract void performSort(int[] array);

    /** Best / average / worst case time complexity, as text. */
    public abstract String getTimeComplexity();

    // ---------- Public sorting API (overloaded methods) ----------

    /**
     * Sorts a COPY of the given array (the original is never changed)
     * and returns the measured result.
     */
    public final SortMetrics sort(int[] originalArray) {
        return sort(originalArray, 0);
    }

    /**
     * Overloaded version with a configuration option: warmUpRuns extra
     * untimed runs are made first so that JVM start-up effects do not make
     * the first algorithm look slower than the others. Only the final run
     * is timed and counted.
     */
    public final SortMetrics sort(int[] originalArray, int warmUpRuns) {
        if (originalArray == null || originalArray.length == 0) {
            throw new IllegalArgumentException("The array must not be null or empty.");
        }
        if (warmUpRuns < 0) {
            throw new IllegalArgumentException("Warm-up runs cannot be negative.");
        }

        // Warm-up runs: sorted copies are thrown away, metrics are reset afterwards.
        for (int run = 0; run < warmUpRuns; run++) {
            performSort(Arrays.copyOf(originalArray, originalArray.length));
        }

        // Copying happens BEFORE the timer starts, so it is not measured.
        int[] workingCopy = Arrays.copyOf(originalArray, originalArray.length);
        resetMetrics();

        long startTime = System.nanoTime();
        performSort(workingCopy);                       // polymorphic call
        long endTime = System.nanoTime();

        executionTimeNanos = endTime - startTime;
        return new SortMetrics(algorithmName, workingCopy.length, comparisonCount,
                swapOrShiftCount, executionTimeNanos, workingCopy);
    }

    // ---------- Helpers for subclasses (protected = visible to children only) ----------

    protected void countComparison() {
        comparisonCount++;
    }

    protected void countSwapOrShift() {
        swapOrShiftCount++;
    }

    /** Swaps two elements and counts the swap. */
    protected void swap(int[] array, int firstIndex, int secondIndex) {
        int temp = array[firstIndex];
        array[firstIndex] = array[secondIndex];
        array[secondIndex] = temp;
        countSwapOrShift();
    }

    // ---------- PerformanceTrackable implementation ----------

    @Override
    public long getComparisonCount() {
        return comparisonCount;
    }

    @Override
    public long getSwapOrShiftCount() {
        return swapOrShiftCount;
    }

    @Override
    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    @Override
    public void resetMetrics() {
        comparisonCount = 0;
        swapOrShiftCount = 0;
        executionTimeNanos = 0;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    @Override
    public String toString() {
        return algorithmName + " [" + getTimeComplexity() + "]";
    }
}
