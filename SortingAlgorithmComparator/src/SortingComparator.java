import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Owns the three sorting algorithms and runs them on identical data.
 * The list is declared with the PARENT type (SortingAlgorithm), so the same
 * loop works for every algorithm: this is runtime polymorphism.
 */
public class SortingComparator {

    public static final int BUBBLE = 0;
    public static final int SELECTION = 1;
    public static final int INSERTION = 2;

    /** Warm-up runs are skipped for very large arrays to save time. */
    private static final int WARM_UP_SIZE_LIMIT = 10_000;
    private static final int WARM_UP_RUNS = 2;

    private final List<SortingAlgorithm> algorithms;

    public SortingComparator() {
        algorithms = new ArrayList<>();
        algorithms.add(new BubbleSort());       // child object stored in parent-type list
        algorithms.add(new SelectionSort());
        algorithms.add(new InsertionSort());
    }

    public SortingAlgorithm getAlgorithm(int index) {
        return algorithms.get(index);
    }

    /** Runs ONE algorithm on a copy of the data (the data itself is never changed). */
    public SortMetrics runSingle(SortingAlgorithm algorithm, int[] data) {
        int warmUps = (data.length <= WARM_UP_SIZE_LIMIT) ? WARM_UP_RUNS : 0;
        return algorithm.sort(data, warmUps);
    }

    /** Runs ALL algorithms on the SAME data, so the comparison is fair. */
    public List<SortMetrics> compareAll(int[] data) {
        List<SortMetrics> results = new ArrayList<>();
        for (SortingAlgorithm algorithm : algorithms) {
            results.add(runSingle(algorithm, data));    // runtime polymorphism
        }
        return results;
    }

    /**
     * Correctness check (done outside the timing): every result must be sorted,
     * have the same length and sum as the original, and be identical to the others.
     */
    public boolean verifyResults(int[] original, List<SortMetrics> results) {
        if (results == null || results.isEmpty()) {
            return false;
        }
        int[] reference = results.get(0).getSortedArray();
        if (!ArrayUtil.isSortedAscending(reference)
                || reference.length != original.length
                || ArrayUtil.sum(reference) != ArrayUtil.sum(original)) {
            return false;
        }
        for (int i = 1; i < results.size(); i++) {
            if (!Arrays.equals(reference, results.get(i).getSortedArray())) {
                return false;
            }
        }
        return true;
    }
}
