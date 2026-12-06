/**
 * Interface that describes anything whose performance can be measured.
 * Any class that implements it promises to provide the three key metrics
 * (comparisons, swaps/shifts, execution time) and a way to reset them.
 */
public interface PerformanceTrackable {

    /** Number of element comparisons made during the most recent run. */
    long getComparisonCount();

    /** Number of swaps (or shifts) made during the most recent run. */
    long getSwapOrShiftCount();

    /** Execution time of the most recent run, in nanoseconds. */
    long getExecutionTimeNanos();

    /** Clears all counters and timers so a fresh run starts from zero. */
    void resetMetrics();

    /** Default method: converts the nanosecond measurement to milliseconds. */
    default double getExecutionTimeMillis() {
        return getExecutionTimeNanos() / 1_000_000.0;
    }
}
