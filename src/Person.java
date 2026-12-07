/**
 * The common superclass for every person the park knows about: members of staff
 * and visitors.
 *
 * <p>Design notes (Part 1):</p>
 * <ul>
 *   <li>All three attributes are {@code final} and {@code private}. There is no
 *       setter anywhere, so once a <code>Person</code> exists it can never be
 *       moved into an invalid state: the only way to change a value is to build
 *       a new object.</li>
 *   <li>Validation lives in this one place, so <code>Staff</code> and
 *       <code>Visitor</code> both inherit exactly the same rules. A caller that
 *       breaks a rule gets an {@link IllegalArgumentException} straight away
 *       instead of a quietly broken object.</li>
 *   <li>The class is <code>abstract</code> because there is no such thing as a
 *       "generic person" in the park - only staff and visitors. The abstract
 *       {@link #describe()} method lets each subclass decide what "all of its
 *       details" means when it is printed.</li>
 * </ul>
 *
 * <p>Only fields and methods that are genuinely shared live here; anything that
 * is specific to a role (a staff member's job, a visitor's ticket) belongs in
 * the subclass.</p>
 */
public abstract class Person {

    /** The youngest age the park will accept for a record. */
    private static final int MINIMUM_AGE = 0;

    /** The oldest age the park will accept for a record. */
    private static final int MAXIMUM_AGE = 120;

    private final String id;
    private final String name;
    private final int age;

    /**
     * Builds a person after validating every value.
     *
     * <p>The constructor is {@code protected} on purpose: only a subclass may
     * call it, so external code cannot create a "plain person".</p>
     *
     * @param id    the person's identifier; digits only, for example "1001"
     * @param name  the person's full name
     * @param age   the person's age in whole years
     * @throws IllegalArgumentException if any value is missing or invalid
     */
    protected Person(String id, String name, int age) {
        this.id = validateIdentifier(id);
        this.name = validateName(name);
        this.age = validateAge(age);
    }

    /**
     * Rejects missing or non-numeric identifiers.
     *
     * <p>A visitor's identifier is how the park recognises the same person
     * twice, so it must be present, and the brief requires digits only.</p>
     *
     * @param id the identifier to check
     * @return the trimmed identifier
     * @throws IllegalArgumentException if the identifier is not digits only
     */
    private static String validateIdentifier(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("A person's id must not be empty.");
        }
        String trimmed = id.trim();
        for (int index = 0; index < trimmed.length(); index++) {
            if (!Character.isDigit(trimmed.charAt(index))) {
                throw new IllegalArgumentException(
                        "A person's id must contain digits only, but was \"" + id + "\".");
            }
        }
        return trimmed;
    }

    /**
     * Rejects missing or too-short names.
     *
     * <p>The comma is rejected as well because a person's details are written to
     * the park's backup file as one comma-separated record per line (Part 7).</p>
     *
     * @param name the name to check
     * @return the trimmed name
     * @throws IllegalArgumentException if the name is empty, too short or holds a comma
     */
    private static String validateName(String name) {
        if (name == null || name.trim().length() < 2) {
            throw new IllegalArgumentException("A person's name must be at least two characters long.");
        }
        String trimmed = name.trim();
        if (trimmed.indexOf(',') >= 0) {
            throw new IllegalArgumentException("A person's name must not contain a comma: \"" + name + "\".");
        }
        return trimmed;
    }

    /**
     * Rejects ages outside the range the park is willing to record.
     *
     * @param age the age to check
     * @return the age, unchanged
     * @throws IllegalArgumentException if the age is negative or unrealistic
     */
    private static int validateAge(int age) {
        if (age < MINIMUM_AGE || age > MAXIMUM_AGE) {
            throw new IllegalArgumentException(
                    "A person's age must be between " + MINIMUM_AGE + " and " + MAXIMUM_AGE
                            + ", but was " + age + ".");
        }
        return age;
    }

    /**
     * Returns the person's numeric identifier.
     *
     * @return the identifier, digits only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the person's full name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the person's age in whole years.
     *
     * @return the age
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the attributes that every person has, formatted for a log line.
     *
     * <p>Subclasses reuse this so that the shared fields are formatted in one
     * place only.</p>
     *
     * @return a short description such as "id=1001, name=Alice Nguyen, age=24"
     */
    protected String basicDetails() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }

    /**
     * Returns every detail of this person, including the role-specific ones.
     *
     * <p>This is the abstract half of the "print me and show all my details"
     * requirement: the shared fields come from here, and each subclass adds its
     * own.</p>
     *
     * @return a complete one-line description
     */
    public abstract String describe();

    /**
     * Printing an object must show all of its details, so {@code toString()}
     * simply returns {@link #describe()}.
     *
     * @return the same text as {@link #describe()}
     */
    @Override
    public String toString() {
        return describe();
    }

    /**
     * Compares two numeric identifiers by their numeric value rather than as
     * text, so that "9" comes before "10".
     *
     * <p>Identifiers are digits only, so comparing the lengths first and then
     * the characters gives the same answer as parsing them, without the risk of
     * an {@link NumberFormatException} on a very long identifier.</p>
     *
     * @param first  the first identifier
     * @param second the second identifier
     * @return a negative number, zero or a positive number, as usual
     */
    public static int compareNumericIds(String first, String second) {
        int lengthDifference = Integer.compare(first.length(), second.length());
        if (lengthDifference != 0) {
            return lengthDifference;
        }
        return first.compareTo(second);
    }
}
