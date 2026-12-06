import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Runs all algorithms on several input sizes and stores the results.
 * For each size ONE random dataset is generated and given to every algorithm.
 */
public class BenchmarkManager {

    private static final int[] DEFAULT_SIZES = {100, 500, 1000, 5000, 10000};

    private final SortingComparator comparator;
    private final Random random;
    private final Map<Integer, List<SortMetrics>> resultsBySize;
    private boolean allResultsCorrect;

    public BenchmarkManager(SortingComparator comparator) {
        this.comparator = comparator;
        this.random = new Random();
        this.resultsBySize = new LinkedHashMap<>();
        this.allResultsCorrect = true;
    }

    public static int[] getDefaultSizes() {
        return DEFAULT_SIZES.clone();
    }

    /** Runs a fresh benchmark; any earlier benchmark results are replaced. */
    public void runBenchmark(int[] sizes, int minValue, int maxValue) {
        if (sizes == null || sizes.length == 0) {
            throw new IllegalArgumentException("At least one input size is required.");
        }
        resultsBySize.clear();
        allResultsCorrect = true;
        for (int size : sizes) {
            System.out.println("  Benchmarking " + ReportPrinter.formatNumber(size) + " elements...");
            int[] data = ArrayUtil.generateRandomArray(size, minValue, maxValue, random);
            List<SortMetrics> results = comparator.compareAll(data);   // same data for all
            if (!comparator.verifyResults(data, results)) {
                allResultsCorrect = false;
            }
            resultsBySize.put(size, results);
        }
    }

    public boolean hasResults() {
        return !resultsBySize.isEmpty();
    }

    public boolean areAllResultsCorrect() {
        return allResultsCorrect;
    }

    public Map<Integer, List<SortMetrics>> getResults() {
        return Collections.unmodifiableMap(resultsBySize);
    }
}
