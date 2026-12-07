import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the park's whole state to a text file and reads it back (Part 7).
 *
 * <p><b>Format decision.</b> One record per line, values separated by commas,
 * with the record type as the first value. That is the plain-text convention
 * suggested in the brief, it can be inspected in any editor, and it restores the
 * whole park from one file rather than a folder of files per attraction. The
 * identifier of an attraction is used as the key that ties the records together,
 * which is only possible because Part 2 gave every attraction a unique
 * identifier. Facilities such as toilets are not part of this backup: the brief
 * scopes the saved state to the attractions, their operators, their queues and
 * their histories.</p>
 *
 * <p><b>Failure handling decisions.</b></p>
 * <ul>
 *   <li>Every stream is opened in a try-with-resources block, so the writer or
 *       reader is closed whether the work succeeds or throws: no leaked file
 *       handles, no half-flushed files.</li>
 *   <li>A missing or unreadable file is reported and {@code null} is returned,
 *       which tells the caller "nothing could be restored, keep what you had"
 *       instead of silently handing back an empty park.</li>
 *   <li>A malformed line is reported with its line number and skipped, so one
 *       damaged record does not cost the rest of the park's data. The save and
 *       load methods therefore never let a {@code NumberFormatException} or an
 *       {@code IllegalArgumentException} escape to crash the program.</li>
 * </ul>
 */
public class ParkFileStore {

    /** Record type written first on the line that holds the park's name. */
    private static final String TYPE_PARK = "PARK";

    /** Record type for a member of staff. */
    private static final String TYPE_STAFF = "STAFF";

    /** Record type for an attraction. */
    private static final String TYPE_ATTRACTION = "ATTRACTION";

    /** Record type linking an attraction to the staff member who operates it. */
    private static final String TYPE_OPERATOR = "OPERATOR";

    /** Record type for a visitor still waiting in an attraction's line. */
    private static final String TYPE_WAITING = "WAITING";

    /** Record type for a visitor already recorded in an attraction's history. */
    private static final String TYPE_HISTORY = "HISTORY";

    /** The field separator used by the file format. */
    private static final String SEPARATOR = ",";

    /**
     * Prevents this utility class from being instantiated.
     */
    private ParkFileStore() {
    }

    /**
     * Saves the park's complete state to a text file.
     *
     * @param park     the park to save; must not be {@code null}
     * @param fileName the file to write
     * @return {@code true} if the file was written completely
     */
    public static boolean save(ThemePark park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("[Storage] SAVE FAILED: a park and a file name are required.");
            return false;
        }

        System.out.println("[Storage] Saving " + park.getName() + " to \"" + fileName + "\"...");
        int recordsWritten = 0;

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            writer.println("# PROG2004 Assessment 2 - theme park backup");
            writer.println("# One record per line, values separated by commas.");
            writer.println("# PARK,name");
            writer.println("# STAFF,id,name,age,role");
            writer.println("# ATTRACTION,id,kind,name,visitorsPerCycle,cyclesRun");
            writer.println("# OPERATOR,attractionId,staffId");
            writer.println("# WAITING,attractionId,visitorId,name,age,ticketType");
            writer.println("# HISTORY,attractionId,visitorId,name,age,ticketType");
            recordsWritten++;

            writer.println(TYPE_PARK + SEPARATOR + clean(park.getName()));

            for (Staff staff : park.getAllStaff()) {
                writer.println(TYPE_STAFF + SEPARATOR + staff.getId() + SEPARATOR + clean(staff.getName())
                        + SEPARATOR + staff.getAge() + SEPARATOR + clean(staff.getRole()));
                recordsWritten++;
            }

            for (Attraction attraction : park.getAttractions()) {
                writer.println(TYPE_ATTRACTION + SEPARATOR + attraction.getId() + SEPARATOR
                        + attraction.getKind() + SEPARATOR + clean(attraction.getName()) + SEPARATOR
                        + attraction.getVisitorsPerCycle() + SEPARATOR + attraction.getCyclesRun());
                recordsWritten++;
            }

            for (Attraction attraction : park.getAttractions()) {
                if (attraction.hasOperator()) {
                    writer.println(TYPE_OPERATOR + SEPARATOR + attraction.getId() + SEPARATOR
                            + attraction.getOperator().getId());
                    recordsWritten++;
                }
            }

            for (Attraction attraction : park.getAttractions()) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.println(visitorRecord(TYPE_WAITING, attraction.getId(), visitor));
                    recordsWritten++;
                }
            }

            for (Attraction attraction : park.getAttractions()) {
                for (Visitor visitor : attraction.getVisitHistory()) {
                    writer.println(visitorRecord(TYPE_HISTORY, attraction.getId(), visitor));
                    recordsWritten++;
                }
            }

            System.out.println("[Storage] SAVE SUCCEEDED: " + recordsWritten + " record(s) written to \""
                    + fileName + "\" (" + park.getAttractionCount() + " attraction(s), "
                    + park.getAllStaff().size() + " staff member(s)).");
            return true;
        } catch (IOException failure) {
            System.out.println("[Storage] SAVE FAILED: could not write \"" + fileName + "\" - "
                    + failure.getMessage());
            return false;
        }
    }

    /**
     * Builds one visitor record line.
     *
     * @param type           the record type
     * @param attractionId   the attraction the record belongs to
     * @param visitor        the visitor to write
     * @return the formatted line, without a line terminator
     */
    private static String visitorRecord(String type, String attractionId, Visitor visitor) {
        return type + SEPARATOR + attractionId + SEPARATOR + visitor.getId() + SEPARATOR
                + clean(visitor.getName()) + SEPARATOR + visitor.getAge() + SEPARATOR
                + clean(visitor.getTicketType());
    }

    /**
     * Removes the field separator from a value so that one value can never break
     * the record structure.
     *
     * <p>The model validates names, roles and ticket types itself, so this is a
     * last line of defence rather than the main guard.</p>
     *
     * @param value the text to clean
     * @return the text with any comma replaced by a semicolon
     */
    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(',', ';').trim();
    }

    /**
     * Reads a previously saved park back into memory.
     *
     * @param fileName the file to read
     * @return the restored park, or {@code null} if the file is missing or could
     *         not be read at all
     */
    public static ThemePark load(String fileName) {
        System.out.println("[Storage] Restoring a park from \"" + fileName + "\"...");

        File file = new File(fileName);
        if (!file.exists() || !file.isFile()) {
            System.out.println("[Storage] RESTORE FAILED: there is no file called \"" + fileName
                    + "\". Nothing was changed.");
            return null;
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException failure) {
            System.out.println("[Storage] RESTORE FAILED: could not read \"" + fileName + "\" - "
                    + failure.getMessage() + ". Nothing was changed.");
            return null;
        }

        System.out.println("[Storage] File opened and closed safely; " + lines.size() + " line(s) read.");

        String parkName = "Restored Theme Park";
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Attraction> attractionsById = new LinkedHashMap<>();
        List<String> operatorRecords = new ArrayList<>();
        List<String> waitingRecords = new ArrayList<>();
        List<String> historyRecords = new ArrayList<>();
        int damagedLines = 0;
        int lineNumber = 0;

        // First pass: everything that does not depend on another record.
        for (String rawLine : lines) {
            lineNumber++;
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                String[] fields = split(line);
                String type = fields[0];
                if (TYPE_PARK.equals(type)) {
                    requireFields(fields, 2);
                    parkName = fields[1];
                } else if (TYPE_STAFF.equals(type)) {
                    requireFields(fields, 5);
                    Staff staff = new Staff(fields[1], fields[2], parseNumber(fields[3], "age"), fields[4]);
                    staffById.put(staff.getId(), staff);
                } else if (TYPE_ATTRACTION.equals(type)) {
                    requireFields(fields, 6);
                    Attraction attraction = createAttraction(fields[1], fields[2], fields[3],
                            parseNumber(fields[4], "visitorsPerCycle"));
                    attraction.restoreCyclesRun(parseNumber(fields[5], "cyclesRun"));
                    attractionsById.put(attraction.getId(), attraction);
                } else if (TYPE_OPERATOR.equals(type)) {
                    requireFields(fields, 3);
                    operatorRecords.add(line);
                } else if (TYPE_WAITING.equals(type) || TYPE_HISTORY.equals(type)) {
                    requireFields(fields, 6);
                    if (TYPE_WAITING.equals(type)) {
                        waitingRecords.add(line);
                    } else {
                        historyRecords.add(line);
                    }
                } else {
                    throw new IllegalArgumentException("unknown record type \"" + type + "\"");
                }
            } catch (IllegalArgumentException problem) {
                damagedLines++;
                System.out.println("[Storage] WARNING line " + lineNumber + ": " + problem.getMessage()
                        + " - line skipped, the rest of the park is still restored.");
            }
        }

        ThemePark park = new ThemePark(parkName);
        for (Staff staff : staffById.values()) {
            park.registerStaff(staff);
        }
        for (Attraction attraction : attractionsById.values()) {
            if (!park.register(attraction)) {
                damagedLines++;
            }
        }

        // Second pass: records that need a staff member or an attraction to exist.
        damagedLines += attachOperators(park, operatorRecords, staffById);
        damagedLines += attachVisitors(park, waitingRecords, true);
        damagedLines += attachVisitors(park, historyRecords, false);

        System.out.println("[Storage] RESTORE FINISHED: " + park.getName() + " restored with "
                + park.getAttractionCount() + " attraction(s), " + park.getAllStaff().size()
                + " staff member(s), " + waitingRecords.size() + " waiting record(s), "
                + historyRecords.size() + " history record(s)"
                + (damagedLines == 0 ? ", no damaged lines." : ", " + damagedLines + " damaged record(s) skipped."));
        return park;
    }

    /**
     * Attaches saved operators to their attractions.
     *
     * @param park             the park being restored
     * @param operatorRecords  the raw operator records
     * @param staffById        the staff members restored in the first pass
     * @return how many records could not be applied
     */
    private static int attachOperators(ThemePark park, List<String> operatorRecords,
            Map<String, Staff> staffById) {
        int failed = 0;
        for (String record : operatorRecords) {
            try {
                String[] fields = split(record);
                Attraction attraction = park.getAttraction(fields[1]);
                if (attraction == null) {
                    throw new IllegalArgumentException("operator record refers to unknown attraction \""
                            + fields[1] + "\"");
                }
                Staff staff = staffById.get(fields[2]);
                if (staff == null) {
                    throw new IllegalArgumentException("operator record refers to unknown staff id \""
                            + fields[2] + "\"");
                }
                attraction.assignOperator(staff);
            } catch (IllegalArgumentException problem) {
                failed++;
                System.out.println("[Storage] WARNING operator record skipped: " + problem.getMessage() + ".");
            }
        }
        return failed;
    }

    /**
     * Recreates visitors and puts them back either in a waiting line or in a
     * history.
     *
     * @param park          the park being restored
     * @param records       the raw visitor records
     * @param intoWaitingLine {@code true} to restore a waiting line, {@code false}
     *                        to restore a history
     * @return how many records could not be applied
     */
    private static int attachVisitors(ThemePark park, List<String> records, boolean intoWaitingLine) {
        int failed = 0;
        for (String record : records) {
            try {
                String[] fields = split(record);
                Attraction attraction = park.getAttraction(fields[1]);
                if (attraction == null) {
                    throw new IllegalArgumentException("visitor record refers to unknown attraction \""
                            + fields[1] + "\"");
                }
                Visitor visitor = new Visitor(fields[2], fields[3], parseNumber(fields[4], "age"), fields[5]);
                if (intoWaitingLine) {
                    attraction.restoreWaitingVisitor(visitor);
                } else {
                    attraction.restoreServedVisitor(visitor);
                }
            } catch (IllegalArgumentException problem) {
                failed++;
                System.out.println("[Storage] WARNING visitor record skipped: " + problem.getMessage() + ".");
            }
        }
        return failed;
    }

    /**
     * Builds the concrete kind of attraction named in a record.
     *
     * @param id               the saved identifier
     * @param kind             the saved kind, "Ride" or "Show"
     * @param name             the saved name
     * @param visitorsPerCycle the saved batch size
     * @return the rebuilt attraction
     * @throws IllegalArgumentException if the kind is unknown or a value is invalid
     */
    private static Attraction createAttraction(String id, String kind, String name, int visitorsPerCycle) {
        if ("Ride".equalsIgnoreCase(kind)) {
            return new Ride(id, name, visitorsPerCycle);
        }
        if ("Show".equalsIgnoreCase(kind)) {
            return new Show(id, name, visitorsPerCycle);
        }
        throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
    }

    /**
     * Splits a record into trimmed fields, keeping empty values so that a
     * missing field is reported rather than silently shifting the others.
     *
     * @param line the line to split
     * @return the fields, with surrounding spaces removed
     */
    private static String[] split(String line) {
        String[] parts = line.split(SEPARATOR, -1);
        for (int index = 0; index < parts.length; index++) {
            parts[index] = parts[index].trim();
        }
        return parts;
    }

    /**
     * Checks that a record has the number of fields its type requires.
     *
     * @param fields   the split fields
     * @param expected the number of fields expected
     * @throws IllegalArgumentException if the count is wrong
     */
    private static void requireFields(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " fields but found " + fields.length);
        }
    }

    /**
     * Parses a numeric field, turning a bad number into a clear message instead
     * of a raw {@code NumberFormatException}.
     *
     * @param value     the text to parse
     * @param fieldName the name of the field, used in the message
     * @return the parsed integer
     * @throws IllegalArgumentException if the text is not a whole number
     */
    private static int parseNumber(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException problem) {
            throw new IllegalArgumentException("the " + fieldName + " field is not a whole number: \"" + value
                    + "\"");
        }
    }
}
