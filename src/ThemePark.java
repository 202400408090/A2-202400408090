import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The whole park: the collection of its attractions, the staff it employs, and
 * the management questions that only make sense across all attractions at once.
 *
 * <p><b>Part 6 - choosing the collections.</b></p>
 * <ul>
 *   <li><b>Attractions are held in a <code>LinkedHashMap&lt;String, Attraction&gt;</code>.</b>
 *       The park must look an attraction up "directly from its identifier,
 *       rather than searching through every one each time", and a
 *       <code>Map</code> keyed by the identifier does that in a single step.
 *       The <code>LinkedHashMap</code> implementation is chosen over a plain
 *       <code>HashMap</code> because it keeps the registration order, so every
 *       report is printed in the same, readable order every run - a plain
 *       <code>HashMap</code> would shuffle the order between runs. A
 *       <code>List</code> would need a linear scan per lookup, and a
 *       <code>Set</code> would hold the objects but not the key.</li>
 *   <li><b>Staff are held in the same shape of map</b>, for exactly the same
 *       reasons, so that the backup file can refer to an operator by identifier
 *       instead of copying the staff member into every record.</li>
 *   <li><b>Distinct visitors are counted with a <code>HashSet&lt;Visitor&gt;</code>.</b>
 *       A set is the collection that enforces uniqueness, which is precisely
 *       what "the same visitor attending more than once is only ever counted
 *       once" asks for. The set can do that because <code>Visitor</code>
 *       overrides <code>equals</code> and <code>hashCode</code> on the
 *       identifier (Part 1). Note that this is deliberately a different choice
 *       from an attraction's history, which uses a <code>List</code> because
 *       the same visitor <i>may</i> appear there several times.</li>
 * </ul>
 *
 * <p>The park itself owns no waiting line or cycle logic: those belong to each
 * attraction. The park only registers, looks up and reports across them.</p>
 */
public class ThemePark {

    private final String name;

    /** Attractions keyed by their unique identifier, in registration order. */
    private final Map<String, Attraction> attractionsById = new LinkedHashMap<>();

    /** Staff keyed by their identifier, in registration order. */
    private final Map<String, Staff> staffById = new LinkedHashMap<>();

    /**
     * Builds an empty park.
     *
     * @param name the park's name, shown in reports
     * @throws IllegalArgumentException if the name is empty
     */
    public ThemePark(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A park must have a name.");
        }
        this.name = name.trim();
    }

    /**
     * Returns the park's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Adds a member of staff to the park's payroll.
     *
     * @param staff the staff member to add
     * @return {@code true} if the staff member was added, {@code false} if the
     *         identifier was already in use
     */
    public boolean registerStaff(Staff staff) {
        if (staff == null) {
            System.out.println("[Park] " + name + ": cannot register a null staff member.");
            return false;
        }
        if (staffById.containsKey(staff.getId())) {
            System.out.println("[Park] " + name + " already employs a staff member with id " + staff.getId()
                    + " - not registered again.");
            return false;
        }
        staffById.put(staff.getId(), staff);
        return true;
    }

    /**
     * Looks a staff member up by identifier without printing anything.
     *
     * @param staffId the identifier to look for
     * @return the staff member, or {@code null} if the park does not employ them
     */
    public Staff getStaff(String staffId) {
        return staffId == null ? null : staffById.get(staffId);
    }

    /**
     * Returns every staff member, in registration order.
     *
     * @return an unmodifiable view of the park's staff
     */
    public Collection<Staff> getAllStaff() {
        return Collections.unmodifiableCollection(staffById.values());
    }

    /**
     * Registers a new attraction with the park (Part 6).
     *
     * <p>The identifier is the key, so registering a second attraction with the
     * same identifier is refused: an identifier that is not unique cannot be
     * used for lookup.</p>
     *
     * @param attraction the attraction to register
     * @return {@code true} if it was registered, {@code false} if the identifier was taken
     */
    public boolean register(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[Park] " + name + ": cannot register a null attraction.");
            return false;
        }
        if (attractionsById.containsKey(attraction.getId())) {
            System.out.println("[Park] " + name + " already has an attraction with id " + attraction.getId()
                    + " (" + attractionsById.get(attraction.getId()).getName() + ") - registration refused.");
            return false;
        }
        attractionsById.put(attraction.getId(), attraction);
        System.out.println("[Park] Registered " + attraction.getKind() + " \"" + attraction.getName()
                + "\" with id " + attraction.getId() + " at " + name + ". Park now holds "
                + attractionsById.size() + " attraction(s).");
        return true;
    }

    /**
     * Looks an attraction up by identifier and reports the result (Part 6).
     *
     * <p>This is the narrated version used by the demonstration. The quiet
     * version, {@link #getAttraction(String)}, exists for the backup code, which
     * must not print a lookup line per record.</p>
     *
     * @param attractionId the identifier to look for
     * @return the attraction, or {@code null} if the park has no such identifier
     */
    public Attraction findAttraction(String attractionId) {
        Attraction found = getAttraction(attractionId);
        if (found == null) {
            System.out.println("[Park] Lookup for id \"" + attractionId + "\": no attraction with that id at "
                    + name + ".");
        } else {
            System.out.println("[Park] Lookup for id \"" + attractionId + "\" found: " + found.describe());
        }
        return found;
    }

    /**
     * Looks an attraction up by identifier without printing anything.
     *
     * @param attractionId the identifier to look for
     * @return the attraction, or {@code null} if it is not registered
     */
    public Attraction getAttraction(String attractionId) {
        return attractionId == null ? null : attractionsById.get(attractionId);
    }

    /**
     * Returns every registered attraction, in registration order.
     *
     * @return an unmodifiable view of the park's attractions
     */
    public Collection<Attraction> getAttractions() {
        return Collections.unmodifiableCollection(attractionsById.values());
    }

    /**
     * Returns how many attractions the park holds.
     *
     * @return the number of registered attractions
     */
    public int getAttractionCount() {
        return attractionsById.size();
    }

    /**
     * Reports, for every attraction, how many "seats" it has served so far
     * (Part 6).
     *
     * <p>A seat is a recorded visit, so the same visitor attending the same
     * attraction three times counts as three seats here.</p>
     */
    public void reportVisitorCounts() {
        System.out.println("[Park] Seats served per attraction at " + name + ":");
        int totalSeats = 0;
        for (Attraction attraction : attractionsById.values()) {
            System.out.println("          " + attraction.getId() + " " + attraction.getKind() + " \""
                    + attraction.getName() + "\": " + attraction.getServedCount() + " seat(s) served, "
                    + attraction.getCyclesRun() + " cycle(s), " + attraction.getWaitingCount() + " waiting.");
            totalSeats += attraction.getServedCount();
        }
        System.out.println("          TOTAL seats served across the park: " + totalSeats + ".");
    }

    /**
     * Counts how many different visitors the park has admitted across all of its
     * attractions (Part 6).
     *
     * <p>Every recorded visit from every attraction's history is added to a
     * single <code>HashSet</code>; duplicates collapse because
     * <code>Visitor</code> defines equality by identifier.</p>
     *
     * @return the number of distinct visitors served anywhere in the park
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractionsById.values()) {
            distinct.addAll(attraction.getVisitHistory());
        }
        return distinct.size();
    }

    /**
     * Reports the park-wide distinct visitor count and explains how it was
     * obtained.
     */
    public void reportDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        int seats = 0;
        for (Attraction attraction : attractionsById.values()) {
            seats += attraction.getServedCount();
            distinct.addAll(attraction.getVisitHistory());
        }
        System.out.println("[Park] Distinct visitors admitted at " + name + ": " + distinct.size()
                + " (from " + seats + " seat(s) served - a visitor who attended several attractions, or the"
                + " same attraction several times, is counted once).");
        System.out.print("          Distinct visitor ids:");
        for (Visitor visitor : distinct) {
            System.out.print(" " + visitor.getId() + "(" + visitor.getName() + ")");
        }
        System.out.println();
    }

    /**
     * Returns the park's one-line description.
     *
     * @return the name and how many attractions it holds
     */
    @Override
    public String toString() {
        return "ThemePark[\"" + name + "\", " + attractionsById.size() + " attraction(s), "
                + staffById.size() + " staff member(s)]";
    }
}
