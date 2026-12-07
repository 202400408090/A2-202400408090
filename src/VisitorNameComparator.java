import java.util.Comparator;

/**
 * Orders visitors by name, and uses the visitor's identifier to decide the order
 * of two visitors who share the same name.
 *
 * <p>Part 4: the visit history has to be shown in two different orders. Age is
 * already handled by {@link Visitor#compareTo(Visitor)} (the "key ingredient"
 * from Part 1), but age has nothing to do with a name-based order, so a second,
 * independent mechanism is needed. That mechanism is
 * <code>Comparator&lt;Visitor&gt;</code>: an ordering that lives outside the
 * class being ordered, so the visitor class does not have to keep growing a
 * method for every possible sort order.</p>
 *
 * <p>The extra attribute (the identifier) is genuinely needed: two visitors
 * called "Sam Taylor" must still be shown in a stable, repeatable order.</p>
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then by numeric identifier.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number, zero or a positive number, as usual
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = String.CASE_INSENSITIVE_ORDER.compare(first.getName(), second.getName());
        if (byName != 0) {
            return byName;
        }
        return Visitor.compareNumericIds(first.getId(), second.getId());
    }

    /**
     * Describes this ordering, so a log line can say which order was used.
     *
     * @return a short description of the ordering
     */
    @Override
    public String toString() {
        return "name (case-insensitive), then visitor id";
    }
}
