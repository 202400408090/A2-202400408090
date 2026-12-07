/**
 * A member of the park's staff: the people who operate attractions and carry out
 * safety inspections.
 *
 * <p>Part 1 design decisions:</p>
 * <ul>
 *   <li><b>Extra attribute:</b> a member of staff holds a role, for example
 *       "Ride Operator" or "Safety Inspector". It is role-specific, so it lives
 *       here rather than in <code>Person</code>.</li>
 *   <li><b>Inspection behaviour:</b> staff are the only objects allowed to run
 *       an inspection. {@link #performInspection(Inspectable, String)} accepts
 *       anything that implements {@link Inspectable}, so the same method works
 *       for a ride and for a toilet even though those two classes share no
 *       ancestor (Part 2).</li>
 * </ul>
 */
public class Staff extends Person {

    private final String role;

    /**
     * Builds a member of staff.
     *
     * @param id   the staff member's identifier; digits only
     * @param name the staff member's full name
     * @param age  the staff member's age in whole years
     * @param role the job this staff member does
     * @throws IllegalArgumentException if any value is invalid
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.trim().length() < 2) {
            throw new IllegalArgumentException("A staff member's role must be at least two characters long.");
        }
        String trimmedRole = role.trim();
        if (trimmedRole.indexOf(',') >= 0) {
            throw new IllegalArgumentException("A staff member's role must not contain a comma: \"" + role + "\".");
        }
        this.role = trimmedRole;
    }

    /**
     * Returns the job this staff member does.
     *
     * @return the role
     */
    public String getRole() {
        return role;
    }

    /**
     * Returns every detail of this staff member, including the role.
     *
     * @return a complete one-line description
     */
    @Override
    public String describe() {
        return "Staff[" + basicDetails() + ", role=" + role + "]";
    }

    /**
     * Carries out a safety inspection of anything that can be inspected.
     *
     * <p>The method only talks to the {@link Inspectable} contract, so it does
     * not know or care whether the target is a ride or a toilet. It closes the
     * object for the duration of the work, records the outcome, and reopens the
     * object afterwards, so the object cannot be used while it is unsafe.</p>
     *
     * @param target  the item to inspect; must not be {@code null}
     * @param outcome the result to record, for example "PASSED - brakes checked"
     */
    public void performInspection(Inspectable target, String outcome) {
        if (target == null) {
            System.out.println("[Inspection] " + getName() + " has nothing to inspect - the target was null.");
            return;
        }
        if (target.isClosedForInspection()) {
            System.out.println("[Inspection] " + getName() + " cannot start: " + target.getInspectionLabel()
                    + " is already closed for an inspection.");
            return;
        }

        System.out.println("[Inspection] " + getName() + " (staff " + getId() + ", " + role
                + ") starts inspecting " + target.getInspectionLabel() + ".");
        target.beginInspection();
        System.out.println("[Inspection]   while the inspection is underway the item is CLOSED -> status: "
                + target.getInspectionStatus() + " (it cannot be used until the inspection finishes).");

        String recordedOutcome = (outcome == null || outcome.trim().isEmpty())
                ? "PASSED - no faults found" : outcome.trim();
        target.recordInspectionResult(recordedOutcome);
        System.out.println("[Inspection]   outcome recorded for " + target.getInspectionLabel()
                + ": " + target.getLastInspectionResult());

        target.endInspection();
        System.out.println("[Inspection] " + getName() + " finished and reopened " + target.getInspectionLabel()
                + " -> status: " + target.getInspectionStatus() + ".");
    }

    /**
     * Carries out an inspection with the default outcome.
     *
     * <p>This overload exists so that the common case ("look at it, it is fine")
     * needs one short call, mirroring the example in the assessment brief.</p>
     *
     * @param target the item to inspect
     */
    public void performInspection(Inspectable target) {
        performInspection(target, "PASSED - no faults found");
    }

    /**
     * Two staff objects are the same person when their numeric identifiers
     * match, which keeps staff consistent with visitors.
     *
     * @param other the object to compare with
     * @return {@code true} if both objects describe the same staff member
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Staff that = (Staff) other;
        return getId().equals(that.getId());
    }

    /**
     * Keeps {@code equals} and hashing consistent.
     *
     * @return the hash code of the identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }
}
