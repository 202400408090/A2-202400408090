/**
 * Holds the state and behaviour every inspectable item needs, in one reusable
 * place.
 *
 * <p>Part 2 design decision: a ride already extends <code>Attraction</code>, so
 * it cannot also extend some "Inspectable" superclass - Java allows only one
 * superclass. Duplicating the closed/outcome bookkeeping in both
 * <code>Ride</code> and <code>Toilet</code> would be worse. Instead this small
 * class <b>is composed into</b> each of them: they own an
 * <code>InspectionRecord</code> and delegate the {@link Inspectable} methods to
 * it. Composition therefore gives code reuse without forcing an artificial
 * inheritance link between a ride and a toilet.</p>
 */
public class InspectionRecord {

    private boolean closedForInspection;
    private String lastResult = "not inspected yet";
    private int inspectionCount;

    /**
     * Reports whether the item is closed for an inspection right now.
     *
     * @return {@code true} while an inspection is underway
     */
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * Returns the status as readable text.
     *
     * @return "CLOSED FOR INSPECTION" or "OPEN"
     */
    public String getStatusText() {
        return closedForInspection ? "CLOSED FOR INSPECTION" : "OPEN";
    }

    /**
     * Closes the item and starts a new inspection.
     */
    public void beginInspection() {
        closedForInspection = true;
        lastResult = "inspection in progress";
    }

    /**
     * Stores the outcome of the current inspection.
     *
     * @param outcome the result to remember
     */
    public void recordInspectionResult(String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            lastResult = "no outcome recorded";
            return;
        }
        lastResult = outcome.trim();
    }

    /**
     * Reopens the item and counts the inspection as finished.
     */
    public void endInspection() {
        closedForInspection = false;
        inspectionCount++;
    }

    /**
     * Returns the outcome of the most recent inspection.
     *
     * @return the recorded result
     */
    public String getLastResult() {
        return lastResult;
    }

    /**
     * Returns how many inspections have been completed.
     *
     * @return the number of finished inspections
     */
    public int getInspectionCount() {
        return inspectionCount;
    }
}
