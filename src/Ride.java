/**
 * A ride such as a roller coaster or a merry-go-round.
 *
 * <p>Part 2: a ride inherits all of the shared machinery from
 * {@link Attraction} and adds only what is specific to rides - the fact that a
 * ride is a piece of machinery that must be inspected for technical reasons, and
 * the rule that a ride only runs when there is somebody to serve.</p>
 *
 * <p>Because a ride is both an attraction and something that can be inspected,
 * the class <code>extends Attraction implements Inspectable</code>. The
 * inspection state itself is not duplicated here: it is delegated to a composed
 * {@link InspectionRecord}, since a ride already uses its single superclass for
 * the attraction machinery.</p>
 */
public class Ride extends Attraction implements Inspectable {

    /** Composition: the reusable inspection state shared with the Toilet class. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Builds a ride.
     *
     * @param id               the unique identifier, for example "R-01"
     * @param name             the ride's name
     * @param visitorsPerCycle how many visitors one dispatch carries
     * @throws IllegalArgumentException if any value is invalid
     */
    public Ride(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    /**
     * Returns the kind of attraction.
     *
     * @return "Ride"
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * A ride only runs when it is safe to do so and there is somebody to serve.
     *
     * <p>This is the ride's own rule, which the shared {@link #runCycle()}
     * asks for. A ride does nothing when its line is empty, and a ride that is
     * closed for an inspection must not move at all.</p>
     *
     * @return the reason the ride cannot run, or {@code null} when it can
     */
    @Override
    public String cycleRefusalReason() {
        if (isClosedForInspection()) {
            return "it is currently CLOSED for an inspection";
        }
        if (getWaitingCount() == 0) {
            return "no one is waiting in its line";
        }
        return null;
    }

    /**
     * Returns a readable name for inspection messages.
     *
     * @return for example "Ride &quot;Thunder Coaster&quot; (R-01)"
     */
    @Override
    public String getInspectionLabel() {
        return "Ride \"" + getName() + "\" (" + getId() + ")";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isClosedForInspection() {
        return inspection.isClosedForInspection();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getInspectionStatus() {
        return inspection.getStatusText();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void beginInspection() {
        inspection.beginInspection();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void recordInspectionResult(String outcome) {
        inspection.recordInspectionResult(outcome);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void endInspection() {
        inspection.endInspection();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getLastInspectionResult() {
        return inspection.getLastResult();
    }

    /**
     * Returns how many inspections this ride has completed.
     *
     * @return the number of finished inspections
     */
    public int getInspectionCount() {
        return inspection.getInspectionCount();
    }

    /**
     * Returns the ride's details, including its inspection state.
     *
     * @return a one-line description
     */
    @Override
    public String describe() {
        return super.describe() + " [inspection: " + inspection.getStatusText() + "]";
    }
}
