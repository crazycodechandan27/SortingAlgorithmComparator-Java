/**
 * Insertion Sort: takes one element (the key) at a time and inserts it into
 * its correct place in the already-sorted left part by SHIFTING larger
 * elements one position to the right.
 */
public class InsertionSort extends SortingAlgorithm {

    public InsertionSort() {
        super("Insertion Sort");
    }

    @Override
    protected void performSort(int[] array) {
        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;
            while (j >= 0) {
                countComparison();              // compare array[j] with key
                if (array[j] > key) {
                    array[j + 1] = array[j];    // shift one place to the right
                    countSwapOrShift();
                    j--;
                } else {
                    break;                      // correct position found
                }
            }
            array[j + 1] = key;                 // insert the key
        }
    }

    @Override
    public String getTimeComplexity() {
        return "Best O(n), Average O(n^2), Worst O(n^2)";
    }
}
