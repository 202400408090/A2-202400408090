import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The shared machinery of every attraction in the park: a waiting line, a record
 * of who has been served, an operator, a batch size, a cycle counter and the
 * behaviour needed to serve visitors.
 *
 * <p><b>Part 2 - where the shared state lives.</b> Everything the two kinds of
 * attraction have in common is written once, here, so that
 * <code>Ride</code> and <code>Show</code> only supply what makes them
 * different. The class is <code>abstract</code> and its constructor is
 * <code>protected</code>, which is how the design stops anyone creating a
 * "generic attraction" that is neither a ride nor a show: the only way to get an
 * <code>Attraction</code> is to pick a real kind.</p>
 *
 * <p><b>Part 2 - the differing rule.</b> The shared {@link #runCycle()} method
 * is <code>final</code>: the order of events (check the operator, ask the kind
 * whether a cycle may start, take visitors from the front of the line, record
 * them in the history, count the cycle) must be identical for every attraction.
 * The one thing that differs - <i>when</i> a cycle may run - is left to the
 * subclass through the abstract {@link #cycleRefusalReason()}. A ride refuses
 * with a reason when nobody is waiting or when it is closed for inspection; a
 * show never refuses once it has an operator. This is the template-method
 * pattern: the skeleton is fixed in the parent, the varying step is supplied by
 * the child.</p>
 *
 * <p><b>Part 3 - the waiting line.</b> The line is a
 * <code>Queue&lt;Visitor&gt;</code>, backed by a {@link LinkedList}. A queue is
 * the data structure that models "first to arrive is first to be served"
 * directly: <code>add</code> appends to the back and <code>poll</code> removes
 * from the front, both in constant time, and the interface makes it impossible
 * to serve someone out of order. A <code>List</code> would allow that mistake,
 * an <code>ArrayList</code> would need an O(n) shift to remove the first
 * element, a <code>Stack</code> or <code>Deque</code> used as a stack would
 * serve the newest visitor first, and a <code>Set</code> would lose both the
 * order and the ability to hold the same visitor twice. Waiting lines also have
 * no fixed cap, which a queue handles naturally.</p>
 *
 * <p><b>Part 4 - the visit history.</b> The history is an
 * <code>ArrayList&lt;Visitor&gt;</code>: it grows without a fixed size, it keeps
 * insertion (service) order, and - unlike a set - it must be allowed to hold the
 * same visitor more than once, because one person can ride the same coaster
 * several times in a day. Walking it with a for-each loop is the idiomatic way to
 * traverse a collection one element at a time.</p>
 */
public abstract class Attraction {

    /** Longest identifier the park accepts. */
    private static final int MAXIMUM_ID_LENGTH = 12;

    /** Smallest batch an attraction may serve in one cycle. */
    private static final int MINIMUM_BATCH = 1;

    /** Largest batch an attraction may serve in one cycle. */
    private static final int MAXIMUM_BATCH = 100;

    /**
     * Guards console output so that the multi-line report of one cycle is never
     * split apart by another thread's report.
     *
     * <p>Part 8 runs several attractions on several threads at the same time,
     * and the console is a resource they all share. Printing is already
     * line-atomic, but a cycle prints a heading, one line per visitor and a
     * summary, and those lines must not be interleaved with another
     * attraction's. Holding this one lock for the duration of a report keeps
     * each block readable without stopping the attractions from working at the
     * same time: the threads still overlap, they only take turns to write.</p>
     */
    private static final Object CONSOLE_LOCK = new Object();

    /** The unique identifier used to look this attraction up (Part 6). */
    private final String id;

    /** The human-readable name of the attraction. */
    private final String name;

    /** How many visitors one cycle serves at most; set by the concrete kind. */
    private final int visitorsPerCycle;

    /** Visitors waiting to be served, oldest arrival first. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Visitors already served, in the order they were served. */
    private final List<Visitor> visitHistory = new ArrayList<>();

    /** The staff member currently running this attraction, or null. */
    private Staff operator;

    /** How many cycles have been completed today. */
    private int cyclesRun;

    /** How many visitors the most recent cycle served. */
    private int lastCycleServedCount;

    /**
     * Builds the shared part of an attraction.
     *
     * <p>{@code protected} so that only a real kind of attraction can be built;
     * the identifier must not contain a comma because it is written to the
     * backup file as part of a comma-separated record (Part 7).</p>
     *
     * @param id              the unique identifier, for example "R-01"
     * @param name            the attraction name
     * @param visitorsPerCycle the maximum number of visitors one cycle serves
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.visitorsPerCycle = validateBatch(visitorsPerCycle);
    }

    /**
     * Checks that an identifier is usable as a park-wide key.
     *
     * @param id the identifier to check
     * @return the trimmed identifier
     * @throws IllegalArgumentException if it is empty, too long or holds an unusable character
     */
    private static String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction's id must not be empty.");
        }
        String trimmed = id.trim();
        if (trimmed.length() > MAXIMUM_ID_LENGTH) {
            throw new IllegalArgumentException(
                    "An attraction's id must be at most " + MAXIMUM_ID_LENGTH + " characters: \"" + id + "\".");
        }
        for (int index = 0; index < trimmed.length(); index++) {
            char character = trimmed.charAt(index);
            boolean allowed = Character.isLetterOrDigit(character) || character == '-';
            if (!allowed) {
                throw new IllegalArgumentException("An attraction's id may only use letters, digits and hyphens: \""
                        + id + "\".");
            }
        }
        return trimmed;
    }

    /**
     * Checks that an attraction name is usable.
     *
     * @param name the name to check
     * @return the trimmed name
     * @throws IllegalArgumentException if the name is empty, too short or holds a comma
     */
    private static String validateName(String name) {
        if (name == null || name.trim().length() < 2) {
            throw new IllegalArgumentException("An attraction's name must be at least two characters long.");
        }
        String trimmed = name.trim();
        if (trimmed.indexOf(',') >= 0) {
            throw new IllegalArgumentException("An attraction's name must not contain a comma: \"" + name + "\".");
        }
        return trimmed;
    }

    /**
     * Checks that a batch size is realistic.
     *
     * @param visitorsPerCycle the batch size to check
     * @return the batch size, unchanged
     * @throws IllegalArgumentException if it is outside the accepted range
     */
    private static int validateBatch(int visitorsPerCycle) {
        if (visitorsPerCycle < MINIMUM_BATCH || visitorsPerCycle > MAXIMUM_BATCH) {
            throw new IllegalArgumentException("Visitors per cycle must be between " + MINIMUM_BATCH + " and "
                    + MAXIMUM_BATCH + ", but was " + visitorsPerCycle + ".");
        }
        return visitorsPerCycle;
    }

    /**
     * Prints one line under the same console lock that a cycle's report uses, so
     * that a line printed by a worker thread can never land in the middle of
     * another attraction's report.
     *
     * <p>Part 8 uses this for the "thread started" and "thread finished"
     * messages; the two locks are the same object, so the calls simply wait for
     * the report that is currently being printed.</p>
     *
     * @param message the line to print
     */
    static void logLine(String message) {
        synchronized (CONSOLE_LOCK) {
            System.out.println(message);
        }
    }

    /**
     * Returns the attraction's unique identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the attraction's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the kind of attraction, used in logs and in the backup file.
     *
     * @return "Ride" or "Show"
     */
    public abstract String getKind();

    /**
     * Returns how many visitors one cycle serves at most.
     *
     * @return the batch size
     */
    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /**
     * Returns the staff member running this attraction, or {@code null}.
     *
     * @return the operator, or {@code null} when the attraction is unstaffed
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Reports whether an operator is assigned.
     *
     * @return {@code true} when someone is running the attraction
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Assigns a member of staff to run this attraction.
     *
     * @param staff the operator to assign; must not be {@code null}
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("[Operator] " + getName() + ": cannot assign a null operator.");
            return;
        }
        this.operator = staff;
        System.out.println("[Operator] " + staff.getName() + " (staff " + staff.getId() + ", " + staff.getRole()
                + ") is now operating " + getName() + " (" + id + ").");
    }

    /**
     * Removes the current operator, leaving the attraction unstaffed.
     *
     * @return the operator that was removed, or {@code null} if there was none
     */
    public Staff removeOperator() {
        if (operator == null) {
            System.out.println("[Operator] " + getName() + " has no operator to remove.");
            return null;
        }
        Staff removed = operator;
        operator = null;
        System.out.println("[Operator] " + removed.getName() + " (staff " + removed.getId()
                + ") is no longer operating " + getName() + " (" + id + ").");
        return removed;
    }

    /**
     * Adds a visitor to the back of the waiting line (Part 3).
     *
     * @param visitor the visitor joining the line; must not be {@code null}
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Queue] " + getName() + ": cannot add a null visitor to the line.");
            return;
        }
        waitingLine.add(visitor);
        System.out.println("[Queue] " + visitor.getName() + " (visitor " + visitor.getId()
                + ") joined the line for " + getName() + " - position " + waitingLine.size() + ".");
    }

    /**
     * Removes and returns the visitor at the front of the line (Part 3).
     *
     * @return the next visitor to be served, or {@code null} if the line is empty
     */
    public Visitor serveNextVisitor() {
        if (waitingLine.isEmpty()) {
            System.out.println("[Queue] " + getName() + " cannot serve anyone: the waiting line is empty.");
            return null;
        }
        Visitor next = waitingLine.poll();
        System.out.println("[Queue] " + getName() + " removed " + next.getName() + " (visitor " + next.getId()
                + ") from the FRONT of the line to be served next.");
        return next;
    }

    /**
     * Prints the waiting line in the order the visitors joined it.
     */
    public void displayWaitingLine() {
        System.out.println("[Queue] Waiting line for " + getName() + " (" + waitingLine.size()
                + " waiting, in arrival order):");
        if (waitingLine.isEmpty()) {
            System.out.println("          <empty>");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("          " + position + ". " + visitor.getSummaryLine());
            position++;
        }
    }

    /**
     * Returns the waiting visitors in arrival order, without handing out the
     * internal queue. Used by the backup code and by the demonstration when it
     * compares a restored park with the original.
     *
     * @return an unmodifiable list of the waiting visitors, front of the line first
     */
    public List<Visitor> getWaitingVisitors() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /**
     * Returns how many visitors are waiting.
     *
     * @return the number of visitors in the line
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Records that a visitor has been served (Part 4).
     *
     * <p>The same visitor may legitimately appear more than once, because one
     * person can be served by the same attraction several times in a day.</p>
     *
     * @param visitor the visitor to record; must not be {@code null}
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[History] " + getName() + ": cannot record a null visitor.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("[History] " + getName() + " recorded that it served " + visitor.getName()
                + " (visitor " + visitor.getId() + "). History now holds " + visitHistory.size() + " record(s).");
    }

    /**
     * Checks whether a particular visitor already appears in the history.
     *
     * <p>The check relies on {@link Visitor#equals(Object)}, which compares
     * identifiers, so a different object describing the same person is still
     * found.</p>
     *
     * @param visitor the visitor to look for
     * @return {@code true} if this attraction has served that visitor
     */
    public boolean hasServed(Visitor visitor) {
        boolean found = visitor != null && visitHistory.contains(visitor);
        System.out.println("[History] Does " + getName() + " already hold " + (visitor == null ? "a null visitor"
                : visitor.getName() + " (visitor " + visitor.getId() + ")") + " in its history? " + found + ".");
        return found;
    }

    /**
     * Returns how many visitors this attraction has served in total, counting
     * repeat visits as separate "seats" (Part 6).
     *
     * @return the number of recorded visits
     */
    public int getServedCount() {
        return visitHistory.size();
    }

    /**
     * Returns the recorded history, in service order, without handing out the
     * internal list.
     *
     * @return an unmodifiable list of served visitors
     */
    public List<Visitor> getVisitHistory() {
        return Collections.unmodifiableList(visitHistory);
    }

    /**
     * Prints the whole history in the order the visitors were served.
     */
    public void displayVisitHistory() {
        System.out.println("[History] Visit history for " + getName() + " (" + visitHistory.size()
                + " record(s), in service order):");
        printVisitors(visitHistory);
    }

    /**
     * Prints the history ordered by the visitors' age (Part 4).
     *
     * <p>{@link Collections#sort(List)} uses the natural ordering of the
     * elements, that is {@link Visitor#compareTo(Visitor)}, which was
     * implemented in Part 1. A copy is sorted so the history itself keeps its
     * service order.</p>
     */
    public void displayVisitHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered);
        System.out.println("[History] Visit history for " + getName() + " ordered by AGE, youngest first ("
                + ordered.size() + " record(s)):");
        printVisitors(ordered);
    }

    /**
     * Prints the history ordered by name and then identifier (Part 4).
     *
     * <p>This order is completely independent of age, so it needs its own
     * comparison mechanism: the {@link VisitorNameComparator}.</p>
     */
    public void displayVisitHistoryByName() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered, new VisitorNameComparator());
        System.out.println("[History] Visit history for " + getName() + " ordered by NAME then VISITOR ID ("
                + ordered.size() + " record(s)):");
        printVisitors(ordered);
    }

    /**
     * Prints a list of visitors one per line, or a note when the list is empty.
     *
     * @param visitors the visitors to print, in the order they should appear
     */
    private void printVisitors(Collection<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("          <no records yet>");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.println("          " + position + ". " + visitor.getSummaryLine());
            position++;
        }
    }

    /**
     * Returns why this kind of attraction cannot start a cycle right now, or
     * {@code null} when it can.
     *
     * <p>This is the one step of the cycle that each kind decides for itself.</p>
     *
     * @return a reason such as "no one is waiting in its line", or {@code null}
     */
    public abstract String cycleRefusalReason();

    /**
     * Runs one cycle of this attraction (Part 5).
     *
     * <p>The sequence is fixed here for every attraction: refuse without an
     * operator, ask the kind whether it may run, take up to the batch size from
     * the front of the line, move those visitors into the history, count the
     * cycle, and report exactly what happened. The report is printed while
     * holding the shared console lock, so several attractions running on several
     * threads never interleave their reports.</p>
     *
     * @return {@code true} if the cycle ran, {@code false} if the attraction correctly refused
     */
    public final boolean runCycle() {
        synchronized (CONSOLE_LOCK) {
            lastCycleServedCount = 0;
            System.out.println("[Cycle] " + getName() + " (" + id + ") is asked to run a cycle.");

            if (!hasOperator()) {
                refuse("it has no operator");
                return false;
            }

            String refusalReason = cycleRefusalReason();
            if (refusalReason != null) {
                refuse(refusalReason);
                return false;
            }

            List<Visitor> servedThisCycle = new ArrayList<>();
            while (servedThisCycle.size() < visitorsPerCycle && !waitingLine.isEmpty()) {
                Visitor visitor = waitingLine.poll();
                visitHistory.add(visitor);
                servedThisCycle.add(visitor);
            }
            cyclesRun++;
            lastCycleServedCount = servedThisCycle.size();

            if (servedThisCycle.isEmpty()) {
                System.out.println("[Cycle] " + getName() + " ran cycle #" + cyclesRun
                        + " to an empty house - 0 visitors served, but the show goes on.");
            } else {
                System.out.println("[Cycle] " + getName() + " ran cycle #" + cyclesRun + " and served "
                        + servedThisCycle.size() + " visitor(s) (batch limit " + visitorsPerCycle + "):");
                for (Visitor visitor : servedThisCycle) {
                    System.out.println("          - " + visitor.getSummaryLine());
                }
            }
            System.out.println("[Cycle] " + getName() + " has now served " + visitHistory.size()
                    + " seat(s) in total over " + cyclesRun + " cycle(s); " + waitingLine.size()
                    + " visitor(s) still waiting.");
            return true;
        }
    }

    /**
     * Prints why a cycle was refused.
     *
     * @param reason the reason the attraction refused to run
     */
    private void refuse(String reason) {
        System.out.println("[Cycle] REFUSED: " + getName() + " (" + id + ") did not run because " + reason + ".");
    }

    /**
     * Returns how many cycles this attraction has completed.
     *
     * @return the cycle count
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns how many visitors the most recent successful cycle served.
     *
     * @return the batch size actually served by the last cycle
     */
    public int getLastCycleServedCount() {
        return lastCycleServedCount;
    }

    /**
     * Restores a waiting visitor from the backup file without logging.
     *
     * <p>Only the storage class uses this. Keeping it separate from
     * {@link #joinLine(Visitor)} means a restore does not pretend that someone
     * walked up to the gate during the demonstration.</p>
     *
     * @param visitor the visitor to put back in the line
     */
    void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.add(visitor);
    }

    /**
     * Restores a served visitor from the backup file without logging.
     *
     * @param visitor the visitor to put back in the history
     */
    void restoreServedVisitor(Visitor visitor) {
        visitHistory.add(visitor);
    }

    /**
     * Restores the cycle count from the backup file.
     *
     * @param cycles the number of cycles the attraction had already run
     */
    void restoreCyclesRun(int cycles) {
        if (cycles >= 0) {
            cyclesRun = cycles;
        }
    }

    /**
     * Returns a one-line description of the attraction's current situation.
     *
     * @return the description used by {@code toString()} and by log lines
     */
    public String describe() {
        String operatorText = (operator == null) ? "no operator" : "operated by " + operator.getName();
        return getKind() + " \"" + name + "\" (" + id + ", " + visitorsPerCycle + " per cycle, " + operatorText
                + ", " + waitingLine.size() + " waiting, " + visitHistory.size() + " served, " + cyclesRun
                + " cycle(s))";
    }

    /**
     * Printing an attraction shows its identity and its current situation.
     *
     * @return the same text as {@link #describe()}
     */
    @Override
    public String toString() {
        return describe();
    }
}
