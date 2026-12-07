/**
 * The contract shared by everything a member of staff may inspect for safety:
 * rides and toilets today, car parks and first-aid stations later.
 *
 * <p>Part 2 design decision: a ride is an attraction and a toilet is a
 * facility, so the two classes have nothing in common in the class hierarchy.
 * An <b>interface</b> is the Java mechanism for a reusable contract between
 * otherwise unrelated types, which is exactly why the inspection behaviour is
 * declared here rather than in <code>Attraction</code>.</p>
 *
 * <p>The contract deliberately holds only what <i>any</i> inspectable thing can
 * promise: it can report who it is, report its current status, be closed while
 * an inspection is underway, be reopened afterwards, and record and report the
 * outcome. Anything about running an attraction - waiting lines, cycles,
 * capacities, operators - has no place here, because a toilet must be able to
 * honour the same contract as a ride.</p>
 */
public interface Inspectable {

    /**
     * Returns a readable name for this item, used in inspection messages.
     *
     * @return for example "Ride &quot;Thunder Coaster&quot; (R-01)"
     */
    String getInspectionLabel();

    /**
     * Reports whether this item is currently closed and therefore unusable.
     *
     * @return {@code true} while an inspection is underway
     */
    boolean isClosedForInspection();

    /**
     * Returns the item's status as readable text, for example "OPEN" or
     * "CLOSED FOR INSPECTION".
     *
     * @return the current status
     */
    String getInspectionStatus();

    /**
     * Marks this item as closed so that it cannot be used while it is being
     * inspected.
     */
    void beginInspection();

    /**
     * Records the outcome of an inspection.
     *
     * @param outcome a description of the result, for example "FAILED - crack in frame"
     */
    void recordInspectionResult(String outcome);

    /**
     * Reopens the item once the inspection has finished.
     */
    void endInspection();

    /**
     * Returns the outcome of the most recent inspection.
     *
     * @return the recorded result, or a message saying it has not been inspected yet
     */
    String getLastInspectionResult();
}
