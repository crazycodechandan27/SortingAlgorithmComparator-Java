/**
 * Bubble Sort: repeatedly compares neighbouring elements and swaps them if
 * they are in the wrong order, so the largest value "bubbles" to the end.
 * Stops early when a whole pass makes no swap (array already sorted).
 */
public class BubbleSort extends SortingAlgorithm {

    public BubbleSort() {
        super("Bubble Sort");
    }

    @Override
    protected void performSort(int[] array) {
        int n = array.length;
        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            // After each pass the last 'pass' elements are already in place.
            for (int j = 0; j < n - 1 - pass; j++) {
                countComparison();
                if (array[j] > array[j + 1]) {
                    swap(array, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;              // no swaps in this pass: array is sorted
            }
        }
    }

    @Override
    public String getTimeComplexity() {
        return "Best O(n), Average O(n^2), Worst O(n^2)";
    }
}
