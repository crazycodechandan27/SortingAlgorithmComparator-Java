import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToLongFunction;

/**
 * Prints all tables and summaries. Winners are always calculated from the
 * measured data; nothing is hard-coded. Ties are reported as ties.
 */
public final class ReportPrinter {

    private static final int LINE_WIDTH = 80;

    private ReportPrinter() {
        // Utility class
    }

    // ------------------------------------------------------------------
    // Small formatting helpers
    // ------------------------------------------------------------------

    /** String.format with a fixed locale, so numbers look the same on every computer. */
    public static String fmt(String pattern, Object... args) {
        return String.format(Locale.US, pattern, args);
    }

    public static String formatNumber(long value) {
        return fmt("%,d", value);
    }

    public static String formatMillis(long nanos) {
        return fmt("%,.3f", nanos / 1_000_000.0);
    }

    private static String repeat(char ch, int count) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < count; i++) {
            text.append(ch);
        }
        return text.toString();
    }

    public static void printHeading(String title) {
        System.out.println();
        System.out.println(repeat('=', LINE_WIDTH));
        System.out.println("  " + title);
        System.out.println(repeat('=', LINE_WIDTH));
    }

    // ------------------------------------------------------------------
    // Single-algorithm result
    // ------------------------------------------------------------------

    public static void printSortResult(SortMetrics metrics, SortingAlgorithm algorithm, int[] original) {
        printHeading(metrics.getAlgorithmName().toUpperCase() + " - RESULT");
        System.out.println("  Algorithm        : " + metrics.getAlgorithmName());
        System.out.println("  Time complexity  : " + algorithm.getTimeComplexity());
        System.out.println("  Input size       : " + formatNumber(metrics.getInputSize()));
        System.out.println("  Original array   : " + ArrayUtil.format(original) + "  (unchanged)");
        System.out.println("  Sorted array     : " + ArrayUtil.format(metrics.getSortedArray()));
        System.out.println("  Comparisons      : " + formatNumber(metrics.getComparisons()));
        System.out.println("  Swaps / Shifts   : " + formatNumber(metrics.getSwapsOrShifts()));
        System.out.println("  Execution time   : " + formatNumber(metrics.getExecutionTimeNanos())
                + " ns (" + formatMillis(metrics.getExecutionTimeNanos()) + " ms)");
    }

    // ------------------------------------------------------------------
    // Comparison table (80 characters wide)
    // ------------------------------------------------------------------

    private static String tableSeparator() {
        return "+" + repeat('-', 16) + "+" + repeat('-', 15) + "+" + repeat('-', 15)
                + "+" + repeat('-', 16) + "+" + repeat('-', 12) + "+";
    }

    public static void printComparisonTable(List<SortMetrics> results) {
        System.out.println(tableSeparator());
        System.out.println(fmt("| %-14s | %13s | %13s | %14s | %10s |",
                "Algorithm", "Comparisons", "Swaps/Shifts", "Time (ns)", "Time (ms)"));
        System.out.println(tableSeparator());
        for (SortMetrics metrics : results) {
            System.out.println(fmt("| %-14s | %,13d | %,13d | %,14d | %,10.3f |",
                    metrics.getAlgorithmName(), metrics.getComparisons(), metrics.getSwapsOrShifts(),
                    metrics.getExecutionTimeNanos(), metrics.getExecutionTimeMillis()));
        }
        System.out.println(tableSeparator());
    }

    public static void printBenchmarkTable(Map<Integer, List<SortMetrics>> results) {
        printHeading("BENCHMARK RESULTS (same random data used for all algorithms)");
        for (Map.Entry<Integer, List<SortMetrics>> entry : results.entrySet()) {
            System.out.println();
            System.out.println("Input size: " + formatNumber(entry.getKey()) + " elements");
            printComparisonTable(entry.getValue());
        }
    }

    // ------------------------------------------------------------------
    // Finding the winners (dynamic, tie-aware)
    // ------------------------------------------------------------------

    private static long lowestValue(List<SortMetrics> results, ToLongFunction<SortMetrics> metric) {
        long lowest = Long.MAX_VALUE;
        for (SortMetrics metrics : results) {
            lowest = Math.min(lowest, metric.applyAsLong(metrics));
        }
        return lowest;
    }

    private static long highestValue(List<SortMetrics> results, ToLongFunction<SortMetrics> metric) {
        long highest = Long.MIN_VALUE;
        for (SortMetrics metrics : results) {
            highest = Math.max(highest, metric.applyAsLong(metrics));
        }
        return highest;
    }

    /** Names of ALL algorithms whose metric equals the given value (more than one name = tie). */
    private static List<String> namesWithValue(List<SortMetrics> results,
                                               ToLongFunction<SortMetrics> metric, long value) {
        List<String> names = new ArrayList<>();
        for (SortMetrics metrics : results) {
            if (metric.applyAsLong(metrics) == value) {
                names.add(metrics.getAlgorithmName());
            }
        }
        return names;
    }

    private static List<String> findLowest(List<SortMetrics> results, ToLongFunction<SortMetrics> metric) {
        return namesWithValue(results, metric, lowestValue(results, metric));
    }

    /** "A", "A and B" or "A, B and C". */
    private static String join(List<String> names) {
        if (names.size() <= 1) {
            return String.join("", names);
        }
        String allButLast = String.join(", ", names.subList(0, names.size() - 1));
        return allButLast + " and " + names.get(names.size() - 1);
    }

    /** Text such as "Insertion Sort (4,950 comparisons)" or "A and B (tie, 0 ns each)". */
    private static String describeLowest(List<SortMetrics> results,
                                         ToLongFunction<SortMetrics> metric, String unit) {
        long best = lowestValue(results, metric);
        List<String> names = namesWithValue(results, metric, best);
        if (names.size() == 1) {
            return names.get(0) + " (" + formatNumber(best) + " " + unit + ")";
        }
        return join(names) + " (tie, " + formatNumber(best) + " " + unit + " each)";
    }

    private static void printWinnerLines(List<SortMetrics> results, String indent) {
        System.out.println(indent + "Lowest execution time : "
                + describeLowest(results, SortMetrics::getExecutionTimeNanos, "ns"));
        System.out.println(indent + "Fewest comparisons    : "
                + describeLowest(results, SortMetrics::getComparisons, "comparisons"));
        System.out.println(indent + "Fewest swaps/shifts   : "
                + describeLowest(results, SortMetrics::getSwapsOrShifts, "swaps/shifts"));
    }

    /** Sentence comparing the slowest result with the fastest (safe against division by zero). */
    private static String slowdownSentence(List<SortMetrics> results) {
        ToLongFunction<SortMetrics> time = SortMetrics::getExecutionTimeNanos;
        long fastest = lowestValue(results, time);
        long slowest = highestValue(results, time);
        if (fastest == slowest) {
            return "All algorithms recorded the same execution time.";
        }
        String slowNames = join(namesWithValue(results, time, slowest));
        String fastNames = join(namesWithValue(results, time, fastest));
        if (fastest <= 0) {
            return "The slowest result belonged to " + slowNames + ".";
        }
        return "The slowest result belonged to " + slowNames + ", which took "
                + fmt("%.1f", (double) slowest / fastest) + " times as long as the fastest result ("
                + fastNames + ").";
    }

    private static void printTimingNote() {
        System.out.println("  Note: comparison and swap/shift counts are exact for the given input, but");
        System.out.println("  execution times vary slightly between runs (JVM and operating-system activity).");
    }

    // ------------------------------------------------------------------
    // Summary of ONE comparison (menu option 7)
    // ------------------------------------------------------------------

    public static void printComparisonSummary(List<SortMetrics> results) {
        printHeading("PERFORMANCE SUMMARY - SINGLE COMPARISON");
        System.out.println("  Input size: " + formatNumber(results.get(0).getInputSize()) + " elements");
        System.out.println();
        printWinnerLines(results, "  ");

        List<String> fastest = findLowest(results, SortMetrics::getExecutionTimeNanos);
        List<String> fewestComparisons = findLowest(results, SortMetrics::getComparisons);
        List<String> fewestSwaps = findLowest(results, SortMetrics::getSwapsOrShifts);

        System.out.println();
        System.out.println("  Conclusion:");
        if (fastest.equals(fewestComparisons) && fastest.equals(fewestSwaps)) {
            System.out.println("  - " + join(fastest) + " delivered the best result on all three measures"
                    + " (time, comparisons, swaps/shifts) for this input.");
        } else {
            System.out.println("  - No single algorithm was best on every measure for this input:");
            System.out.println("    lowest time -> " + join(fastest) + "; fewest comparisons -> "
                    + join(fewestComparisons) + "; fewest swaps/shifts -> " + join(fewestSwaps) + ".");
        }
        System.out.println("  - " + slowdownSentence(results));
        System.out.println();
        printTimingNote();
    }

    // ------------------------------------------------------------------
    // Summary of the benchmark (menu option 8 -> option 9)
    // ------------------------------------------------------------------

    /** Adds up the three metrics of each algorithm over all input sizes. */
    private static List<SortMetrics> buildTotals(Map<Integer, List<SortMetrics>> results) {
        Map<String, long[]> sums = new LinkedHashMap<>();   // name -> {comparisons, swaps, nanos}
        for (List<SortMetrics> list : results.values()) {
            for (SortMetrics metrics : list) {
                long[] total = sums.get(metrics.getAlgorithmName());
                if (total == null) {
                    total = new long[3];
                    sums.put(metrics.getAlgorithmName(), total);
                }
                total[0] += metrics.getComparisons();
                total[1] += metrics.getSwapsOrShifts();
                total[2] += metrics.getExecutionTimeNanos();
            }
        }
        List<SortMetrics> totals = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : sums.entrySet()) {
            long[] t = entry.getValue();
            // Input size 0 and an empty array: a "totals" record does not describe one array.
            totals.add(new SortMetrics(entry.getKey(), 0, t[0], t[1], t[2], new int[0]));
        }
        return totals;
    }

    private static void printTimeMatrix(Map<Integer, List<SortMetrics>> results) {
        List<SortMetrics> first = results.values().iterator().next();
        StringBuilder separator = new StringBuilder("+" + repeat('-', 10));
        StringBuilder header = new StringBuilder(fmt("| %-8s ", "Size"));
        for (SortMetrics metrics : first) {
            separator.append("+").append(repeat('-', 18));
            header.append(fmt("| %16s ", metrics.getAlgorithmName()));
        }
        separator.append("+");
        header.append("|");

        System.out.println();
        System.out.println("Execution time (ms) for each input size:");
        System.out.println(separator);
        System.out.println(header);
        System.out.println(separator);
        for (Map.Entry<Integer, List<SortMetrics>> entry : results.entrySet()) {
            StringBuilder row = new StringBuilder(fmt("| %-8s ", formatNumber(entry.getKey())));
            for (SortMetrics metrics : entry.getValue()) {
                row.append(fmt("| %,16.3f ", metrics.getExecutionTimeMillis()));
            }
            row.append("|");
            System.out.println(row);
        }
        System.out.println(separator);
    }

    public static void printBenchmarkSummary(Map<Integer, List<SortMetrics>> results) {
        printHeading("PERFORMANCE SUMMARY - BENCHMARK ACROSS INPUT SIZES");

        // 1. Winners for each input size (a tie gives a "win" to every tied algorithm).
        Map<String, Integer> timeWins = new LinkedHashMap<>();
        System.out.println();
        System.out.println("Results for each input size:");
        for (Map.Entry<Integer, List<SortMetrics>> entry : results.entrySet()) {
            System.out.println("  Input size " + formatNumber(entry.getKey()) + ":");
            printWinnerLines(entry.getValue(), "    ");
            for (String name : findLowest(entry.getValue(), SortMetrics::getExecutionTimeNanos)) {
                timeWins.merge(name, 1, Integer::sum);
            }
        }

        // 2. Time matrix and overall totals.
        printTimeMatrix(results);
        List<SortMetrics> totals = buildTotals(results);
        System.out.println();
        System.out.println("Overall totals (sum over all input sizes):");
        printComparisonTable(totals);

        System.out.println();
        System.out.println("Input sizes at which each algorithm was fastest:");
        for (SortMetrics total : totals) {
            System.out.println(fmt("  %-14s : %d of %d", total.getAlgorithmName(),
                    timeWins.getOrDefault(total.getAlgorithmName(), 0), results.size()));
        }

        // 3. Conclusion, built from the measured totals.
        List<String> fastestTotal = findLowest(totals, SortMetrics::getExecutionTimeNanos);
        long fastestTotalNanos = lowestValue(totals, SortMetrics::getExecutionTimeNanos);
        List<String> fewestComparisons = findLowest(totals, SortMetrics::getComparisons);
        List<String> fewestSwaps = findLowest(totals, SortMetrics::getSwapsOrShifts);

        int largestSize = 0;
        for (int size : results.keySet()) {
            largestSize = Math.max(largestSize, size);
        }

        System.out.println();
        System.out.println("  Conclusion:");
        if (fastestTotal.size() == 1) {
            String name = fastestTotal.get(0);
            System.out.println("  - " + name + " had the lowest total execution time ("
                    + formatMillis(fastestTotalNanos) + " ms) and was the fastest algorithm at "
                    + timeWins.getOrDefault(name, 0) + " of " + results.size() + " input size(s).");
        } else {
            System.out.println("  - " + join(fastestTotal) + " tied for the lowest total execution time ("
                    + formatMillis(fastestTotalNanos) + " ms).");
        }
        System.out.println("  - " + join(fewestComparisons) + " made the fewest comparisons overall, and "
                + join(fewestSwaps) + " made the fewest swaps/shifts overall.");
        System.out.println("  - At the largest size tested (" + formatNumber(largestSize) + " elements): "
                + slowdownSentence(results.get(largestSize)));
        System.out.println();
        printTimingNote();
    }
}
