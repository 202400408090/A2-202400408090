/**
 * A person who comes to the park to enjoy its attractions.
 *
 * <p>Part 1 design decisions:</p>
 * <ul>
 *   <li><b>Extra attribute:</b> a visitor holds a ticket type, which is
 *       appropriate to the visitor's role and costs nothing to validate.</li>
 *   <li><b>Two ways to construct:</b> {@link #Visitor(String, String, int)}
 *       supplies the park's standard ticket ("Day Pass") when the caller does
 *       not care. This is worthwhile here because almost every visitor walks up
 *       to the gate with a normal day ticket, so the short form removes noise
 *       from the demonstration without removing control.</li>
 *   <li><b>Identity:</b> two visitor objects are the same person when their
 *       numeric identifiers match. {@link #equals(Object)} and
 *       {@link #hashCode()} express that, which is what lets a
 *       <code>HashSet</code> (Part 6) and <code>List.contains</code> (Part 4)
 *       recognise the same person every time.</li>
 *   <li><b>Ordering:</b> {@link #compareTo(Visitor)} orders visitors by age,
 *       with the identifier as a tie-breaker so that the order is always the
 *       same. The class therefore implements <code>Comparable&lt;Visitor&gt;</code>,
 *       which is the mechanism Part 4 reuses to sort the visit history by age.</li>
 * </ul>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    private final String ticketType;

    /**
     * Builds a visitor who holds the park's default ticket type.
     *
     * @param id   the visitor's identifier; digits only
     * @param name the visitor's full name
     * @param age  the visitor's age in whole years
     * @throws IllegalArgumentException if any value is invalid
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /**
     * Builds a visitor with an explicit ticket type.
     *
     * @param id         the visitor's identifier; digits only
     * @param name       the visitor's full name
     * @param age        the visitor's age in whole years
     * @param ticketType the ticket the visitor holds, for example "Season Pass"
     * @throws IllegalArgumentException if any value is invalid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().length() < 2) {
            throw new IllegalArgumentException("A visitor's ticket type must be at least two characters long.");
        }
        String trimmedTicketType = ticketType.trim();
        if (trimmedTicketType.indexOf(',') >= 0) {
            throw new IllegalArgumentException(
                    "A visitor's ticket type must not contain a comma: \"" + ticketType + "\".");
        }
        this.ticketType = trimmedTicketType;
    }

    /**
     * Returns the ticket the visitor holds.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Returns a short form of the visitor's details, used inside queue, cycle
     * and history log lines where the full description would be too long.
     *
     * @return a one-line summary such as "Alice Nguyen (visitor 1001, age 24, Day Pass)"
     */
    public String getSummaryLine() {
        return getName() + " (visitor " + getId() + ", age " + getAge() + ", " + ticketType + ")";
    }

    /**
     * Returns every detail of this visitor, including the ticket type.
     *
     * @return a complete one-line description
     */
    @Override
    public String describe() {
        return "Visitor[" + basicDetails() + ", ticket=" + ticketType + "]";
    }

    /**
     * Orders visitors by age, youngest first, and falls back to the identifier
     * so that two visitors of the same age always sort the same way.
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number, as usual
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return compareNumericIds(getId(), other.getId());
    }

    /**
     * Two visitors are the same person when they carry the same numeric
     * identifier. The name, age and ticket are deliberately ignored: the same
     * person is still the same person if a detail in the record differs.
     *
     * @param other the object to compare with
     * @return {@code true} if both objects describe the same visitor
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Visitor that = (Visitor) other;
        return getId().equals(that.getId());
    }

    /**
     * Keeps {@code equals} and hashing consistent: every visitor with the same
     * identifier lands in the same hash bucket.
     *
     * @return the hash code of the identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }
}
