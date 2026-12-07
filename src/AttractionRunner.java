/**
 * The work one attraction does when the park runs several attractions at the
 * same time (Part 8).
 *
 * <p>The task runs a fixed number of cycles and, after each one that actually
 * ran, adds the visitors it served to the shared {@link VisitorTally}. The
 * attraction itself needs no knowledge of threads: this class is the Runnable
 * that a worker thread executes, which keeps the concurrency concerns in one
 * place.</p>
 */
public class AttractionRunner implements Runnable {

    private final Attraction attraction;
    private final int cyclesToRun;
    private final VisitorTally tally;
    private final long pauseMillis;

    /**
     * Builds a task that runs one attraction's cycles.
     *
     * @param attraction  the attraction to run
     * @param cyclesToRun how many cycles the attraction should attempt
     * @param tally       the shared park-wide tally to update
     * @param pauseMillis a small pause between cycles so that the attractions
     *                    visibly overlap; use 0 for no pause
     */
    public AttractionRunner(Attraction attraction, int cyclesToRun, VisitorTally tally, long pauseMillis) {
        if (attraction == null || tally == null) {
            throw new IllegalArgumentException("A runner needs an attraction and a tally.");
        }
        if (cyclesToRun < 1) {
            throw new IllegalArgumentException("A runner must run at least one cycle.");
        }
        this.attraction = attraction;
        this.cyclesToRun = cyclesToRun;
        this.tally = tally;
        this.pauseMillis = Math.max(0, pauseMillis);
    }

    /**
     * Runs this attraction's cycles on the calling thread.
     *
     * <p>Each attraction is touched by exactly one thread, so the attraction's
     * own collections never need synchronising. The only state shared between
     * threads is the tally, and that is thread-safe.</p>
     */
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        Attraction.logLine("[Thread " + threadName + "] STARTED running " + attraction.getName() + " ("
                + attraction.getId() + ") for " + cyclesToRun + " cycle(s).");

        for (int cycle = 1; cycle <= cyclesToRun; cycle++) {
            boolean ran = attraction.runCycle();
            if (ran) {
                tally.recordCycle(attraction.getLastCycleServedCount());
            }
            if (pauseMillis > 0 && cycle < cyclesToRun) {
                try {
                    Thread.sleep(pauseMillis);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    Attraction.logLine("[Thread " + threadName + "] was interrupted while running "
                            + attraction.getName() + " - stopping early.");
                    return;
                }
            }
        }

        Attraction.logLine("[Thread " + threadName + "] FINISHED " + attraction.getName() + " after "
                + attraction.getCyclesRun() + " cycle(s); it has served " + attraction.getServedCount()
                + " seat(s) in total.");
    }

    /**
     * Returns the attraction this task runs.
     *
     * @return the attraction
     */
    public Attraction getAttraction() {
        return attraction;
    }
}
