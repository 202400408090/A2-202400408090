/**
 * A show such as a live performance or a parade.
 *
 * <p>Part 2: a show shares the whole core of an attraction - identifier, name,
 * waiting line, served history, operator, batch size, cycles - and differs in
 * exactly one rule: <b>a performance goes ahead whether or not anybody is
 * waiting</b>, so a show never refuses a cycle once it has an operator.</p>
 *
 * <p>A show is <b>not</b> inspectable: it is only performers on a stage, so
 * there is no machinery to certify. That is why this class does not implement
 * {@link Inspectable}, while {@link Ride} does.</p>
 */
public class Show extends Attraction {

    /**
     * Builds a show.
     *
     * @param id               the unique identifier, for example "S-01"
     * @param name             the show's name
     * @param visitorsPerCycle the theatre's capacity for one performance
     * @throws IllegalArgumentException if any value is invalid
     */
    public Show(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    /**
     * Returns the kind of attraction.
     *
     * @return "Show"
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * A show never refuses a cycle for its own reasons: the performance happens
     * even to an empty house, so an empty line is not a reason to stop.
     *
     * <p>The shared {@link #runCycle()} still enforces the rule that every
     * attraction needs an operator.</p>
     *
     * @return always {@code null}
     */
    @Override
    public String cycleRefusalReason() {
        return null;
    }
}
