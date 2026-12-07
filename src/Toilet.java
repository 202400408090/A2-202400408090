/**
 * A park facility that visitors use but that is <b>not</b> an attraction: it has
 * no waiting line, no operator and no cycles, yet it must still be inspected by
 * staff for safety.
 *
 * <p>Part 2: this class exists to prove that the {@link Inspectable} contract
 * really is independent of the attraction hierarchy. <code>Toilet</code> shares
 * no ancestor with <code>Ride</code>, but a member of staff inspects both
 * through the same method.</p>
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;

    /** Composition: the reusable inspection state, not duplicated here. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Builds a toilet facility.
     *
     * @param id   the facility identifier, for example "T-01"
     * @param name the facility name shown in logs
     * @throws IllegalArgumentException if the identifier or name is invalid
     */
    public Toilet(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility's id must not be empty.");
        }
        if (name == null || name.trim().length() < 2) {
            throw new IllegalArgumentException("A facility's name must be at least two characters long.");
        }
        this.id = id.trim();
        this.name = name.trim();
    }

    /**
     * Returns the facility's identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the facility's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a readable name for inspection messages.
     *
     * @return for example "Toilet &quot;Main Plaza Toilet&quot; (T-01)"
     */
    @Override
    public String getInspectionLabel() {
        return "Toilet \"" + name + "\" (" + id + ")";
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
     * Returns the facility's details for printing.
     *
     * @return a one-line description
     */
    @Override
    public String toString() {
        return "Toilet[id=" + id + ", name=" + name + ", status=" + inspection.getStatusText()
                + ", inspections completed=" + inspection.getInspectionCount() + "]";
    }
}
