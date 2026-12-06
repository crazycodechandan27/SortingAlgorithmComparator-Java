import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point and menu-driven console interface of the
 * Sorting Algorithm Comparator.
 */
public class Main {

    private static final int LARGE_INPUT_WARNING = 20_000;

    private final InputHelper input;
    private final SortingComparator comparator;
    private final BenchmarkManager benchmarkManager;

    private int[] currentArray;                 // null until the user creates an array
    private List<SortMetrics> lastComparison;   // null until option 7 has been used

    public Main(Scanner scanner) {
        this.input = new InputHelper(scanner);
        this.comparator = new SortingComparator();
        this.benchmarkManager = new BenchmarkManager(comparator);
        this.currentArray = null;
        this.lastComparison = null;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new Main(scanner).run();
        }
    }

    // ------------------------------------------------------------------
    // Main loop
    // ------------------------------------------------------------------

    private void run() {
        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = input.readMenuChoice("Enter your choice (1-10): ");
                try {
                    running = handleChoice(choice);
                } catch (NoSuchElementException e) {
                    throw e;                    // input ended: handled below
                } catch (IllegalArgumentException e) {
                    System.out.println("Operation failed: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Input ended. Exiting the application.");
        }
    }

    /** Runs the chosen menu option. Returns false when the user chooses Exit. */
    private boolean handleChoice(int choice) {
        switch (choice) {
            case 1:
                enterUserArray();
                break;
            case 2:
                generateRandomArray();
                break;
            case 3:
                displayOriginalArray();
                break;
            case 4:
                sortWith(SortingComparator.BUBBLE);
                break;
            case 5:
                sortWith(SortingComparator.SELECTION);
                break;
            case 6:
                sortWith(SortingComparator.INSERTION);
                break;
            case 7:
                compareAllAlgorithms();
                break;
            case 8:
                runBenchmark();
                break;
            case 9:
                showPerformanceSummary();
                break;
            case 10:
                System.out.println();
                System.out.println("Thank you for using the Sorting Algorithm Comparator. Goodbye!");
                return false;
            default:
                System.out.println();
                System.out.println("Invalid choice! Please enter a number from 1 to 10.");
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Menu display
    // ------------------------------------------------------------------

    private void printMenu() {
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("                        SORTING ALGORITHM COMPARATOR");
        System.out.println("================================================================================");
        if (currentArray == null) {
            System.out.println("  Current array: none (use option 1 or 2 to create one)");
        } else {
            System.out.println("  Current array: " + ReportPrinter.formatNumber(currentArray.length) + " element(s)");
        }
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("   1.  Enter a User-Defined Array");
        System.out.println("   2.  Generate a Random Array");
        System.out.println("   3.  Display Original Array");
        System.out.println("   4.  Sort Using Bubble Sort");
        System.out.println("   5.  Sort Using Selection Sort");
        System.out.println("   6.  Sort Using Insertion Sort");
        System.out.println("   7.  Compare All Three Algorithms");
        System.out.println("   8.  Benchmark Different Input Sizes");
        System.out.println("   9.  Display Performance Summary");
        System.out.println("  10.  Exit");
        System.out.println("================================================================================");
    }

    // ------------------------------------------------------------------
    // Menu operations
    // ------------------------------------------------------------------

    private void enterUserArray() {
        ReportPrinter.printHeading("ENTER A USER-DEFINED ARRAY");
        int size = input.readInt("Enter the array size (1-" + ArrayUtil.MAX_MANUAL_SIZE + "): ",
                1, ArrayUtil.MAX_MANUAL_SIZE);
        currentArray = input.readIntegers(size);
        System.out.println("Array created successfully.");
        System.out.println("Original array: " + ArrayUtil.format(currentArray));
    }

    private void generateRandomArray() {
        ReportPrinter.printHeading("GENERATE A RANDOM ARRAY");
        int size = input.readInt("Enter the array size (1-" + ReportPrinter.formatNumber(ArrayUtil.MAX_ARRAY_SIZE)
                + "): ", 1, ArrayUtil.MAX_ARRAY_SIZE);
        int[] range = input.readValueRange(1, 1000);
        currentArray = ArrayUtil.generateRandomArray(size, range[0], range[1]);
        System.out.println("Random array generated (" + size + " elements, values " + range[0]
                + " to " + range[1] + ").");
        System.out.println("Original array: " + ArrayUtil.format(currentArray));
    }

    private void displayOriginalArray() {
        if (!requireArray()) {
            return;
        }
        ReportPrinter.printHeading("ORIGINAL ARRAY");
        System.out.println("  Size  : " + ReportPrinter.formatNumber(currentArray.length));
        System.out.println("  Array : " + ArrayUtil.format(currentArray, 100));
    }

    private void sortWith(int algorithmIndex) {
        if (!requireArray()) {
            return;
        }
        warnIfLarge(currentArray.length);
        SortingAlgorithm algorithm = comparator.getAlgorithm(algorithmIndex);   // parent-type reference
        SortMetrics metrics = comparator.runSingle(algorithm, currentArray);
        ReportPrinter.printSortResult(metrics, algorithm, currentArray);
    }

    private void compareAllAlgorithms() {
        if (!requireArray()) {
            return;
        }
        warnIfLarge(currentArray.length);
        List<SortMetrics> results = comparator.compareAll(currentArray);
        lastComparison = results;

        ReportPrinter.printHeading("COMPARISON OF ALL ALGORITHMS (identical input data)");
        System.out.println("  Input size     : " + ReportPrinter.formatNumber(currentArray.length));
        System.out.println("  Original array : " + ArrayUtil.format(currentArray) + "  (unchanged)");
        System.out.println("  Sorted array   : " + ArrayUtil.format(results.get(0).getSortedArray()));
        System.out.println();
        ReportPrinter.printComparisonTable(results);

        boolean correct = comparator.verifyResults(currentArray, results);
        System.out.println("  Correctness check: " + (correct
                ? "all algorithms produced the same correctly sorted output."
                : "WARNING - the outputs differ or are not sorted!"));
        System.out.println("  Choose option 9 to see the performance summary.");
    }

    private void runBenchmark() {
        ReportPrinter.printHeading("BENCHMARK DIFFERENT INPUT SIZES");
        System.out.println("  1. Default sizes (100, 500, 1000, 5000, 10000)");
        System.out.println("  2. Custom sizes");
        int option = input.readInt("Choose an option (1-2): ", 1, 2);
        int[] sizes;
        if (option == 1) {
            sizes = BenchmarkManager.getDefaultSizes();
        } else {
            sizes = input.readSizeList(ArrayUtil.MAX_ARRAY_SIZE, 10);
        }
        int[] range = input.readValueRange(1, 10000);

        System.out.println();
        System.out.println("Running the benchmark. Large sizes may take a few seconds...");
        benchmarkManager.runBenchmark(sizes, range[0], range[1]);

        ReportPrinter.printBenchmarkTable(benchmarkManager.getResults());
        System.out.println();
        System.out.println("  Correctness check: " + (benchmarkManager.areAllResultsCorrect()
                ? "all algorithms produced identical, correctly sorted output for every size."
                : "WARNING - some outputs differ or are not sorted!"));
        System.out.println("  Choose option 9 to see the performance summary.");
    }

    private void showPerformanceSummary() {
        boolean anyData = false;
        if (lastComparison != null) {
            ReportPrinter.printComparisonSummary(lastComparison);
            anyData = true;
        }
        if (benchmarkManager.hasResults()) {
            ReportPrinter.printBenchmarkSummary(benchmarkManager.getResults());
            anyData = true;
        }
        if (!anyData) {
            System.out.println();
            System.out.println("No performance data yet. Please run option 7 (Compare All Three Algorithms)");
            System.out.println("or option 8 (Benchmark Different Input Sizes) first.");
        }
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    /** Prints a message and returns false when no array has been created yet. */
    private boolean requireArray() {
        if (currentArray == null) {
            System.out.println();
            System.out.println("No array available yet. Please create one using option 1 or option 2 first.");
            return false;
        }
        return true;
    }

    private void warnIfLarge(int size) {
        if (size > LARGE_INPUT_WARNING) {
            System.out.println();
            System.out.println("Note: " + ReportPrinter.formatNumber(size)
                    + " elements is large; slower algorithms may take several seconds...");
        }
    }
}
