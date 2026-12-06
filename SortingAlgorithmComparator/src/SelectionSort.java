/**
 * Selection Sort: in every pass, finds the smallest element of the unsorted
 * part and swaps it into its final position. It makes very few swaps but
 * always makes the same number of comparisons.
 */
public class SelectionSort extends SortingAlgorithm {

    public SelectionSort() {
        super("Selection Sort");
    }

    @Override
    protected void performSort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                countComparison();
                if (array[j] < array[minIndex]) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {            // swap only when really needed
                swap(array, i, minIndex);
            }
        }
    }

    @Override
    public String getTimeComplexity() {
        return "Best O(n^2), Average O(n^2), Worst O(n^2)";
    }
}
