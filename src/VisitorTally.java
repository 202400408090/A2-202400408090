import java.util.concurrent.atomic.AtomicInteger;

/**
 * The single, park-wide tally of visitors served (Part 8).
 *
 * <p>Several attractions update this one value at the same time, from several
 * threads. A plain {@code int} with {@code total = total + served} would be
 * wrong: the read, the addition and the write are three separate steps, so two
 * threads can both read the same old value and the second write silently loses
 * the first thread's update (a lost update).</p>
 *
 * <p>{@link AtomicInteger} is Java's built-in mechanism for exactly this case:
 * {@link AtomicInteger#addAndGet(int)} performs the read-add-write as one
 * indivisible operation, so no update can be lost and no lock has to be managed
 * by hand. Every attraction's thread calls {@link #recordCycle(int)} and the
 * final total is always the sum of everything that actually ran.</p>
 *
 * <p>This counter is deliberately kept outside {@code Attraction}: an attraction
 * should not have to know about the rest of the park, and one shared counter is
 * less error-prone than each attraction owning part of a total.</p>
 */
public class VisitorTally {

    /** Total visitors served by every attraction in the park, updated atomically. */
    private final AtomicInteger totalServed = new AtomicInteger(0);

    /** Total cycles completed across the park, updated atomically. */
    private final AtomicInteger totalCycles = new AtomicInteger(0);

    /**
     * Records one completed cycle and the visitors it served.
     *
     * @param visitorsServed how many visitors that cycle served
     */
    public void recordCycle(int visitorsServed) {
        if (visitorsServed > 0) {
            totalServed.addAndGet(visitorsServed);
        }
        totalCycles.incrementAndGet();
    }

    /**
     * Returns the park-wide total of visitors served so far.
     *
     * @return the running total
     */
    public int getTotalServed() {
        return totalServed.get();
    }

    /**
     * Returns the park-wide total of completed cycles so far.
     *
     * @return the running cycle total
     */
    public int getTotalCycles() {
        return totalCycles.get();
    }

    /**
     * Returns the tally for printing.
     *
     * @return the total served and the total cycles
     */
    @Override
    public String toString() {
        return "VisitorTally[served=" + totalServed.get() + ", cycles=" + totalCycles.get() + "]";
    }
}
