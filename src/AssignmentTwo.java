import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The entry point of the assessment: a short, scripted simulation of one day at
 * a theme park, used to demonstrate each of the eight parts of the brief.
 *
 * <p>There is no menu and no user interface. The console output is the only
 * window into the running system, so every method that changes something prints
 * a line saying what it changed. {@link #main(String[])} is split into eight
 * clearly labelled segments, one per part, and each segment builds the objects it
 * needs from scratch so that the parts can be read (and marked) independently.</p>
 *
 * <p>Run with {@code java AssignmentTwo} from the compiled output directory; a
 * file called {@code park-backup.csv} is created next to the working directory
 * by Part 7.</p>
 */
public class AssignmentTwo {

    /** The backup file written and read by Part 7. */
    private static final String BACKUP_FILE = "park-backup.csv";

    /** A file name that deliberately does not exist, used to test the missing-file case. */
    private static final String MISSING_FILE = "no-such-backup-file.csv";

    /** A hand-made, deliberately damaged backup file, used to test error handling. */
    private static final String DAMAGED_FILE = "park-backup-damaged.csv";

    /**
     * Builds the object graph, runs the eight demonstrations and exits.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        printBanner("PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System");
        System.out.println("One day at the park is simulated below. The program is split into the eight parts");
        System.out.println("of the brief; each part builds its own objects, so the parts can be read independently.");

        partOneModelTheParksPeople();
        partTwoModelTheParksAttractions();
        partThreeTheWaitingLine();
        partFourTheVisitHistory();
        partFiveOperatingAnAttraction();
        partSixManagingThePark();
        partSevenBackingUpAndRestoringThePark();
        partEightRunningTheParkConcurrently();

        printBanner("END OF DEMONSTRATION - all eight parts have been exercised");
    }

    /* ================================================================================================
     * PART 1 - MODELLING THE PARK'S PEOPLE
     * ================================================================================================ */

    /**
     * Creates staff and visitors, prints them to show all details, proves that an
     * invalid object cannot be built, and shows that visitors can be ordered by
     * age.
     */
    private static void partOneModelTheParksPeople() {
        printBanner("PART 1 - MODELLING THE PARK'S PEOPLE");

        System.out.println("Creating two staff members and four visitors, then printing each one.");
        Staff operator = new Staff("9001", "Mia Wong", 34, "Ride Operator");
        Staff inspector = new Staff("9002", "Ari Khan", 41, "Safety Inspector");
        Visitor alice = new Visitor("1001", "Alice Nguyen", 24, "Season Pass");
        Visitor ben = new Visitor("1002", "Ben Okafor", 8);
        Visitor cleo = new Visitor("1003", "Cleo Martins", 52, "Day Pass");
        Visitor dev = new Visitor("1004", "Dev Patel", 31, "Day Pass");

        System.out.println("Every detail is printed, because each class overrides describe() and toString():");
        System.out.println("  " + operator);
        System.out.println("  " + inspector);
        System.out.println("  " + alice);
        System.out.println("  " + ben);
        System.out.println("  " + cleo);
        System.out.println("  " + dev);
        System.out.println("  Ben was built with the convenience constructor, so his ticket defaults to \""
                + ben.getTicketType() + "\".");

        System.out.println();
        System.out.println("The constructor is the gatekeeper: invalid objects are refused, never created.");
        try {
            new Visitor("V1005", "Bad Id", 20);
        } catch (IllegalArgumentException rejected) {
            System.out.println("  rejected id   -> " + rejected.getMessage());
        }
        try {
            new Visitor("1006", "Ed", -3);
        } catch (IllegalArgumentException rejected) {
            System.out.println("  rejected age  -> " + rejected.getMessage());
        }
        try {
            new Staff("9003", " ", 30, "Usher");
        } catch (IllegalArgumentException rejected) {
            System.out.println("  rejected name -> " + rejected.getMessage());
        }

        System.out.println();
        System.out.println("Two different objects can still describe the same person, which matters from Part 4 on:");
        Visitor aliceAgain = new Visitor("1001", "Alice Nguyen", 24, "Season Pass");
        System.out.println("  alice.equals(aliceAgain) = " + alice.equals(aliceAgain)
                + ", identical hashCodes = " + (alice.hashCode() == aliceAgain.hashCode())
                + " -> the park recognises one person even with two objects.");

        System.out.println();
        List<Visitor> group = new ArrayList<>();
        group.add(alice);
        group.add(ben);
        group.add(cleo);
        group.add(dev);
        System.out.println("Visitors in the order they were created: " + namesAndAges(group));
        Collections.sort(group);
        System.out.println("The same visitors ordered by AGE, using Visitor.compareTo (Comparable<Visitor>):");
        for (Visitor visitor : group) {
            System.out.println("  " + visitor.getSummaryLine());
        }
        System.out.println("  -> the ordering is a property of the visitor class, usable anywhere a visitor is sorted.");
    }

    /* ================================================================================================
     * PART 2 - MODELLING THE PARK'S ATTRACTIONS
     * ================================================================================================ */

    /**
     * Creates a ride, a show and a toilet; assigns and removes an operator; and
     * has a staff member inspect a ride and a toilet through the one shared
     * contract, showing each object closed while its inspection is underway.
     */
    private static void partTwoModelTheParksAttractions() {
        printBanner("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Staff rideOperator = new Staff("9001", "Mia Wong", 34, "Ride Operator");
        Staff showOperator = new Staff("9003", "Lena Ortiz", 28, "Show Operator");
        Staff inspector = new Staff("9002", "Ari Khan", 41, "Safety Inspector");

        Ride coaster = new Ride("R-01", "Thunder Coaster", 4);
        Show parade = new Show("S-01", "Starlight Parade", 25);
        Toilet toilet = new Toilet("T-01", "Main Plaza Toilet");

        System.out.println("Created one ride, one show and one toilet:");
        System.out.println("  " + coaster);
        System.out.println("  " + parade);
        System.out.println("  " + toilet);
        System.out.println("  Ride and Show share the Attraction core; Toilet is a facility and shares no ancestor with");
        System.out.println("  either of them, yet a ride and a toilet can both be inspected.");

        System.out.println();
        System.out.println("Assigning, removing and re-assigning an operator on the ride:");
        coaster.assignOperator(rideOperator);
        Staff removed = coaster.removeOperator();
        System.out.println("  removed operator: " + (removed == null ? "none" : removed.getName()));
        coaster.assignOperator(rideOperator);
        parade.assignOperator(showOperator);

        System.out.println();
        System.out.println("The inspector inspects the ride and the toilet through the same Inspectable contract:");
        inspector.performInspection(coaster, "PASSED - restraints, brakes and track checked");
        System.out.println("  Ride status now: " + coaster.getInspectionStatus() + "; last result: \""
                + coaster.getLastInspectionResult() + "\"; inspections completed: "
                + coaster.getInspectionCount() + ".");
        inspector.performInspection(toilet, "FAILED - blocked drain; plumber called, facility reopened");
        System.out.println("  Toilet status now: " + toilet.getInspectionStatus() + "; last result: \""
                + toilet.getLastInspectionResult() + "\".");

        System.out.println();
        System.out.println("A show is deliberately NOT inspectable: Show does not implement Inspectable, so");
        System.out.println("  inspector.performInspection(parade, \"...\") would not compile. The compiler enforces");
        System.out.println("  the safety rule that only machinery and facilities are inspected, not performers.");
    }

    /* ================================================================================================
     * PART 3 - THE WAITING LINE
     * ================================================================================================ */

    /**
     * Adds several visitors to a line, displays it, removes the next visitor to be
     * served, and displays the line again - including the empty-line case.
     */
    private static void partThreeTheWaitingLine() {
        printBanner("PART 3 - THE WAITING LINE");

        Ride coaster = new Ride("R-01", "Thunder Coaster", 4);
        Visitor nina = new Visitor("2001", "Nina Alvarez", 29);
        Visitor omar = new Visitor("2002", "Omar Haddad", 12);
        Visitor priya = new Visitor("2003", "Priya Raman", 36);
        Visitor quinn = new Visitor("2004", "Quinn Lee", 19);
        Visitor rosa = new Visitor("2005", "Rosa Marino", 45);

        System.out.println("Five visitors join the line one at a time, in arrival order:");
        coaster.joinLine(nina);
        coaster.joinLine(omar);
        coaster.joinLine(priya);
        coaster.joinLine(quinn);
        coaster.joinLine(rosa);

        System.out.println();
        coaster.displayWaitingLine();

        System.out.println();
        System.out.println("Removing the visitor who should be served next, twice:");
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();

        System.out.println();
        coaster.displayWaitingLine();
        System.out.println("  -> still in arrival order: the first to join is the first to be served, with no cap on");
        System.out.println("     how many may wait, which is exactly what a Queue models.");

        System.out.println();
        System.out.println("Draining the rest of the line to show what happens on an empty line:");
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();

        System.out.println();
        coaster.displayWaitingLine();
    }

    /* ================================================================================================
     * PART 4 - THE VISIT HISTORY
     * ================================================================================================ */

    /**
     * Records several visitors in an attraction's history, checks whether a given
     * visitor appears, reports the count, and displays the history in both of the
     * required orders.
     */
    private static void partFourTheVisitHistory() {
        printBanner("PART 4 - THE VISIT HISTORY");

        Ride coaster = new Ride("R-01", "Thunder Coaster", 4);
        Visitor samOlder = new Visitor("3001", "Sam Taylor", 41);
        Visitor alex = new Visitor("3002", "Alex Kim", 27);
        Visitor samYounger = new Visitor("3003", "Sam Taylor", 19);
        Visitor jordan = new Visitor("3004", "Jordan Blake", 33);

        System.out.println("Recording visitors in the order they were served (Alex is served twice, which is allowed):");
        coaster.recordVisit(samOlder);
        coaster.recordVisit(alex);
        coaster.recordVisit(samYounger);
        coaster.recordVisit(jordan);
        coaster.recordVisit(alex);

        System.out.println();
        coaster.displayVisitHistory();

        System.out.println();
        System.out.println("Searching the history with a brand new Visitor object for the same person:");
        coaster.hasServed(new Visitor("3002", "Alex Kim", 27));
        coaster.hasServed(new Visitor("3099", "Nobody Here", 30));
        System.out.println("  Recorded visits (seats) in the history: " + coaster.getServedCount() + ".");

        System.out.println();
        coaster.displayVisitHistoryByAge();
        System.out.println("  -> needs no extra class: Collections.sort uses Visitor's own Comparable order.");
        System.out.println();
        coaster.displayVisitHistoryByName();
        System.out.println("  -> a wholly independent order, so it needs the VisitorNameComparator; the two");
        System.out.println("     visitors called \"Sam Taylor\" are separated by their visitor id.");
    }

    /* ================================================================================================
     * PART 5 - OPERATING AN ATTRACTION
     * ================================================================================================ */

    /**
     * Sets up rides and shows, assigns operators and waiting visitors, runs
     * cycles, and shows the queue, history and cycle count before and after -
     * including every case where an attraction correctly refuses to run.
     */
    private static void partFiveOperatingAnAttraction() {
        printBanner("PART 5 - OPERATING AN ATTRACTION");

        Staff rideOperator = new Staff("9001", "Mia Wong", 34, "Ride Operator");
        Staff secondOperator = new Staff("9004", "Hugo Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("9003", "Lena Ortiz", 28, "Show Operator");

        Ride coaster = new Ride("R-01", "Thunder Coaster", 4);
        Ride wheel = new Ride("R-02", "Sky Wheel", 2);
        Show parade = new Show("S-01", "Starlight Parade", 25);

        coaster.assignOperator(rideOperator);
        wheel.assignOperator(secondOperator);
        parade.assignOperator(showOperator);

        System.out.println("Six visitors join the coaster's line:");
        for (int number = 1; number <= 6; number++) {
            coaster.joinLine(new Visitor("400" + number, "Coaster Guest " + number, 18 + number));
        }

        System.out.println();
        System.out.println("State BEFORE any cycle runs:");
        printAttractionState(coaster);
        printAttractionState(wheel);
        printAttractionState(parade);

        System.out.println();
        System.out.println("Cycle 1 on the coaster (batch limit 4):");
        coaster.runCycle();
        System.out.println("Cycle 2 on the coaster (two visitors left):");
        coaster.runCycle();
        System.out.println("Cycle 3 on the coaster - nobody left, so a ride must refuse:");
        coaster.runCycle();

        System.out.println();
        System.out.println("The show runs even though nobody is waiting: a performance goes ahead to an empty house.");
        parade.runCycle();

        System.out.println();
        System.out.println("The wheel's operator is removed, so the wheel must refuse:");
        wheel.removeOperator();
        wheel.runCycle();
        wheel.assignOperator(secondOperator);

        System.out.println();
        System.out.println("The coaster is closed for a safety inspection that is still underway, so it must refuse:");
        coaster.joinLine(new Visitor("4007", "Coaster Guest 7", 25));
        coaster.beginInspection();
        System.out.println("  inspection status during the check: " + coaster.getInspectionStatus());
        coaster.runCycle();
        coaster.endInspection();
        System.out.println("  inspection finished, status: " + coaster.getInspectionStatus()
                + " - the ride may run again:");
        coaster.runCycle();

        System.out.println();
        System.out.println("State AFTER all cycles:");
        printAttractionState(coaster);
        printAttractionState(wheel);
        printAttractionState(parade);
        System.out.println("  -> the batch size lives in the attraction, the cycle rule lives in the subclass, and the");
        System.out.println("     waiting line and history are the same collections used in Parts 3 and 4.");
    }

    /* ================================================================================================
     * PART 6 - MANAGING THE PARK
     * ================================================================================================ */

    /**
     * Registers several attractions of different kinds, looks one up by its
     * identifier, reports each attraction's visitor count, and reports the number
     * of distinct visitors across the park.
     */
    private static void partSixManagingThePark() {
        printBanner("PART 6 - MANAGING THE PARK");

        ThemePark park = new ThemePark("Southern Cross Theme Park");
        Staff mia = new Staff("9001", "Mia Wong", 34, "Ride Operator");
        Staff hugo = new Staff("9004", "Hugo Silva", 30, "Ride Operator");
        Staff lena = new Staff("9003", "Lena Ortiz", 28, "Show Operator");
        park.registerStaff(mia);
        park.registerStaff(hugo);
        park.registerStaff(lena);

        Ride coaster = new Ride("R-01", "Thunder Coaster", 4);
        Ride wheel = new Ride("R-02", "Sky Wheel", 2);
        Show parade = new Show("S-01", "Starlight Parade", 25);
        park.register(coaster);
        park.register(wheel);
        park.register(parade);

        System.out.println();
        System.out.println("The identifier is the key, so a duplicate is refused:");
        park.register(new Ride("R-01", "Thunder Coaster (copy)", 4));

        System.out.println();
        System.out.println("Looking an attraction up directly by its identifier:");
        park.findAttraction("R-01");
        park.findAttraction("X-99");

        coaster.assignOperator(mia);
        wheel.assignOperator(hugo);
        parade.assignOperator(lena);

        Visitor v1 = new Visitor("5001", "Ada Brown", 22);
        Visitor v2 = new Visitor("5002", "Bo Chen", 35);
        Visitor v3 = new Visitor("5003", "Cara Diaz", 17);
        Visitor v4 = new Visitor("5004", "Dan Evans", 44);
        Visitor v5 = new Visitor("5005", "Eve Fischer", 29);
        Visitor v6 = new Visitor("5006", "Finn Gray", 12);
        Visitor v7 = new Visitor("5007", "Gia Haddad", 51);

        System.out.println();
        System.out.println("Filling the lines and running each attraction:");
        coaster.joinLine(v1);
        coaster.joinLine(v2);
        coaster.joinLine(v3);
        coaster.joinLine(v4);
        coaster.joinLine(v5);
        coaster.runCycle();
        coaster.runCycle();

        wheel.joinLine(v1);
        wheel.joinLine(v2);
        wheel.runCycle();

        parade.joinLine(v2);
        parade.joinLine(v6);
        parade.joinLine(v7);
        parade.runCycle();

        System.out.println();
        park.reportVisitorCounts();
        System.out.println();
        park.reportDistinctVisitors();
        System.out.println("  -> " + v1.getName() + " rode two attractions and " + v2.getName()
                + " rode two; seats are 10 but only 7 different people were admitted.");
    }

    /* ================================================================================================
     * PART 7 - BACKING UP AND RESTORING THE PARK
     * ================================================================================================ */

    /**
     * Builds a park with several attractions, each with waiting and already
     * served visitors, saves it, restores it into a fresh park and compares the
     * two - then shows what happens with a missing and with a damaged file.
     */
    private static void partSevenBackingUpAndRestoringThePark() {
        printBanner("PART 7 - BACKING UP AND RESTORING THE PARK");

        ThemePark original = new ThemePark("Portfolio Park");
        Staff ghostOperator = new Staff("9101", "Nora Fischer", 37, "Ride Operator");
        Staff dolphinOperator = new Staff("9102", "Owen Price", 45, "Show Operator");
        original.registerStaff(ghostOperator);
        original.registerStaff(dolphinOperator);

        Ride ghost = new Ride("R-10", "Ghost Train", 3);
        Show dolphin = new Show("S-10", "Dolphin Show", 20);
        original.register(ghost);
        original.register(dolphin);
        ghost.assignOperator(ghostOperator);
        dolphin.assignOperator(dolphinOperator);

        ghost.joinLine(new Visitor("6001", "Hana Ito", 26));
        ghost.joinLine(new Visitor("6002", "Isaac Jones", 38));
        ghost.joinLine(new Visitor("6003", "Jade Khan", 15));
        ghost.joinLine(new Visitor("6004", "Kofi Lang", 47));
        ghost.runCycle();
        ghost.runCycle();
        ghost.joinLine(new Visitor("6005", "Lena Moreau", 33));
        ghost.joinLine(new Visitor("6006", "Milo Novak", 21));

        dolphin.joinLine(new Visitor("6007", "Nia Okoro", 9));
        dolphin.joinLine(new Visitor("6008", "Otto Park", 58));
        dolphin.runCycle();

        System.out.println();
        System.out.println("The park that will be saved:");
        printParkState(original);

        System.out.println();
        boolean saved = ParkFileStore.save(original, BACKUP_FILE);

        System.out.println();
        ThemePark restored = ParkFileStore.load(BACKUP_FILE);
        if (restored != null) {
            compareParks(original, restored);
        } else {
            System.out.println("  the restore returned nothing, so the demonstration cannot compare the parks.");
        }

        System.out.println();
        System.out.println("=== Failure case 1: the backup file does not exist ===");
        ThemePark nothing = ParkFileStore.load(MISSING_FILE);
        System.out.println("  load() returned: " + (nothing == null
                ? "null, so the caller keeps the park it already had and the program carries on."
                : "a park (unexpected)."));
        System.out.println("  the program is still running: saved earlier = " + saved);

        System.out.println();
        System.out.println("=== Failure case 2: the backup file exists but holds damaged lines ===");
        writeDamagedBackup(DAMAGED_FILE);
        ThemePark damaged = ParkFileStore.load(DAMAGED_FILE);
        if (damaged != null) {
            System.out.println("  the good records survived the damaged ones:");
            printParkState(damaged);
        }
    }

    /* ================================================================================================
     * PART 8 - RUNNING THE PARK CONCURRENTLY
     * ================================================================================================ */

    /**
     * Runs several attractions at the same time on a pool of worker threads, has
     * every attraction update one shared park-wide total, waits for the pool to
     * finish, and reports the final total.
     */
    private static void partEightRunningTheParkConcurrently() {
        printBanner("PART 8 - RUNNING THE PARK CONCURRENTLY");

        ThemePark park = new ThemePark("Concurrent Park");
        Staff mia = new Staff("9301", "Ivy Chen", 30, "Ride Operator");
        Staff hugo = new Staff("9302", "Marco Rossi", 35, "Ride Operator");
        Staff lena = new Staff("9303", "Sana Iqbal", 27, "Show Operator");
        park.registerStaff(mia);
        park.registerStaff(hugo);
        park.registerStaff(lena);

        Ride comet = new Ride("R-20", "Comet", 3);
        Ride cars = new Ride("R-21", "Bumper Cars", 2);
        Show fireworks = new Show("S-20", "Fireworks", 15);
        park.register(comet);
        park.register(cars);
        park.register(fireworks);
        comet.assignOperator(mia);
        cars.assignOperator(hugo);
        fireworks.assignOperator(lena);

        System.out.println();
        System.out.println("Filling three lines so that every planned cycle has somebody to serve:");
        for (int number = 1; number <= 12; number++) {
            comet.joinLine(new Visitor(String.valueOf(8000 + number), "Comet Guest " + number, 20 + number));
        }
        for (int number = 1; number <= 9; number++) {
            cars.joinLine(new Visitor(String.valueOf(8100 + number), "Cars Guest " + number, 20 + number));
        }
        for (int number = 1; number <= 10; number++) {
            fireworks.joinLine(new Visitor(String.valueOf(8200 + number), "Fireworks Guest " + number, 20 + number));
        }

        VisitorTally tally = new VisitorTally();
        List<Runnable> tasks = new ArrayList<>();
        tasks.add(new AttractionRunner(comet, 3, tally, 60));
        tasks.add(new AttractionRunner(cars, 3, tally, 60));
        tasks.add(new AttractionRunner(fireworks, 2, tally, 60));

        System.out.println();
        System.out.println("Handing " + tasks.size() + " attractions to a pool of 3 worker threads. Each thread");
        System.out.println("runs its own attraction's cycles while the others do the same; the pool's shutdown()");
        System.out.println("and awaitTermination() then wait for every worker to finish together.");
        System.out.println("One cycle's report is printed under a shared console lock, so the logs below stay");
        System.out.println("readable while the threads still run at the same time.");
        int servedBefore = comet.getServedCount() + cars.getServedCount() + fireworks.getServedCount();
        System.out.println("Seats served before the concurrent run: " + servedBefore);

        ExecutorService pool = Executors.newFixedThreadPool(3);
        long startMillis = System.currentTimeMillis();
        try {
            for (Runnable task : tasks) {
                pool.submit(task);
            }
            pool.shutdown();
            boolean finished = pool.awaitTermination(30, TimeUnit.SECONDS);
            long elapsed = System.currentTimeMillis() - startMillis;
            System.out.println("[Part 8] every worker finished before the timeout: " + finished + " ("
                    + elapsed + " ms)");
            if (!finished) {
                pool.shutdownNow();
                System.out.println("[Part 8] the pool timed out and was shut down forcibly.");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            pool.shutdownNow();
            System.out.println("[Part 8] the main thread was interrupted while waiting; workers were stopped.");
        }

        int seatsAfter = comet.getServedCount() + cars.getServedCount() + fireworks.getServedCount();
        System.out.println();
        System.out.println("Per attraction, after the concurrent run:");
        printAttractionState(comet);
        printAttractionState(cars);
        printAttractionState(fireworks);

        System.out.println();
        System.out.println("The shared, thread-safe tally reports " + tally.getTotalServed()
                + " visitor(s) served over " + tally.getTotalCycles() + " cycle(s).");
        System.out.println("Adding the three histories gives           " + (seatsAfter - servedBefore)
                + " visitor(s) served during the run.");
        System.out.println("The two numbers agree: " + (tally.getTotalServed() == seatsAfter - servedBefore)
                + " - an AtomicInteger cannot lose an update, so no visitor is lost or counted twice.");
    }

    /* ================================================================================================
     * SHARED HELPERS - printing, comparing and file fixtures used by the demonstrations above
     * ================================================================================================ */

    /**
     * Prints a banner so that each part of the demonstration is easy to find in
     * the console output.
     *
     * @param title the text to print inside the banner
     */
    private static void printBanner(String title) {
        System.out.println();
        System.out.println("==================================================================================");
        System.out.println(title);
        System.out.println("==================================================================================");
    }

    /**
     * Prints the current state of one attraction in a single, comparable line.
     *
     * @param attraction the attraction to describe
     */
    private static void printAttractionState(Attraction attraction) {
        String inspection = "";
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            inspection = ", inspection=" + ride.getInspectionStatus();
        }
        System.out.println("  " + attraction.getId() + " " + attraction.getKind() + " \""
                + attraction.getName() + "\": operator="
                + (attraction.hasOperator() ? attraction.getOperator().getName() : "none")
                + ", waiting=" + attraction.getWaitingCount() + ", served=" + attraction.getServedCount()
                + ", cycles=" + attraction.getCyclesRun() + inspection);
    }

    /**
     * Prints every attraction in a park, plus its staff.
     *
     * @param park the park to describe
     */
    private static void printParkState(ThemePark park) {
        System.out.println("  " + park);
        for (Staff staff : park.getAllStaff()) {
            System.out.println("    staff: " + staff);
        }
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("    " + attraction.getKind() + " \"" + attraction.getName() + "\" ("
                    + attraction.getId() + "), operator="
                    + (attraction.hasOperator() ? attraction.getOperator().getName() : "none")
                    + ", waiting=" + attraction.getWaitingCount() + " ["
                    + visitorIds(attraction.getWaitingVisitors()) + "], served=" + attraction.getServedCount()
                    + " [" + visitorIds(attraction.getVisitHistory()) + "]");
        }
    }

    /**
     * Compares a restored park with the original and reports the result for each
     * attraction.
     *
     * @param original the park that was saved
     * @param restored the park that was loaded back
     */
    private static void compareParks(ThemePark original, ThemePark restored) {
        System.out.println("Comparing the original park with the restored park:");
        boolean allMatch = original.getName().equals(restored.getName())
                && original.getAttractionCount() == restored.getAttractionCount()
                && original.getAllStaff().size() == restored.getAllStaff().size();
        System.out.println("  park name: \"" + original.getName() + "\" -> \"" + restored.getName() + "\"");
        System.out.println("  attractions: " + original.getAttractionCount() + " -> "
                + restored.getAttractionCount() + ", staff: " + original.getAllStaff().size() + " -> "
                + restored.getAllStaff().size());

        for (Attraction before : original.getAttractions()) {
            Attraction after = restored.getAttraction(before.getId());
            if (after == null) {
                System.out.println("  " + before.getId() + " -> MISSING after restore");
                allMatch = false;
                continue;
            }
            String beforeOperator = before.hasOperator() ? before.getOperator().getName() : "none";
            String afterOperator = after.hasOperator() ? after.getOperator().getName() : "none";
            boolean matches = beforeOperator.equals(afterOperator)
                    && before.getVisitorsPerCycle() == after.getVisitorsPerCycle()
                    && before.getCyclesRun() == after.getCyclesRun()
                    && before.getWaitingVisitors().equals(after.getWaitingVisitors())
                    && before.getVisitHistory().equals(after.getVisitHistory());
            allMatch = allMatch && matches;
            System.out.println("  " + before.getId() + " \"" + before.getName() + "\" -> "
                    + (matches ? "MATCH" : "MISMATCH"));
            System.out.println("      operator: " + beforeOperator + " -> " + afterOperator
                    + ", batch size: " + before.getVisitorsPerCycle() + " -> " + after.getVisitorsPerCycle()
                    + ", cycles: " + before.getCyclesRun() + " -> " + after.getCyclesRun());
            System.out.println("      waiting: " + before.getWaitingCount() + " -> " + after.getWaitingCount()
                    + "  [" + visitorIds(before.getWaitingVisitors()) + "] -> ["
                    + visitorIds(after.getWaitingVisitors()) + "]");
            System.out.println("      served: " + before.getServedCount() + " -> " + after.getServedCount()
                    + "  [" + visitorIds(before.getVisitHistory()) + "] -> ["
                    + visitorIds(after.getVisitHistory()) + "]");
        }
        System.out.println("  RESULT: " + (allMatch
                ? "the restored park matches the original in attractions, operators, queues and histories."
                : "differences were found - see the lines above."));
    }

    /**
     * Writes a hand-made backup file that deliberately contains damaged records,
     * so the restore code can be shown coping with them.
     *
     * @param fileName the file to write
     */
    private static void writeDamagedBackup(String fileName) {
        System.out.println("Writing a deliberately damaged backup to \"" + fileName + "\":");
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            writer.println("# a hand-made backup: six valid records and four damaged ones");
            writer.println("PARK,Damaged Park");
            writer.println("STAFF,9201,Nora Fischer,37,Ride Operator");
            writer.println("ATTRACTION,R-90,Ride,Haunted Hall,5,2");
            writer.println("OPERATOR,R-90,9201");
            writer.println("WAITING,R-90,7001,Tom Baker,44,Day Pass");
            writer.println("WAITING,R-90,7002,Tom Baker");
            writer.println("WAITING,R-90,7003,Lucy Gray,not-a-number,Day Pass");
            writer.println("ATTRACTION,R-91,Train,Wrong Kind,4,0");
            writer.println("MYSTERY,1,2,3");
            writer.println("HISTORY,R-90,7004,Ana Costa,31,Day Pass");
            System.out.println("  the file now holds a good park plus a truncated record, a non-numeric age, an");
            System.out.println("  unknown attraction kind and an unknown record type.");
        } catch (IOException failure) {
            System.out.println("  could not write the test file: " + failure.getMessage());
        }
    }

    /**
     * Joins the identifiers of a list of visitors into one string.
     *
     * @param visitors the visitors to list
     * @return the identifiers, separated by commas
     */
    private static String visitorIds(List<Visitor> visitors) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < visitors.size(); index++) {
            if (index > 0) {
                builder.append(", ");
            }
            builder.append(visitors.get(index).getId());
        }
        return builder.toString();
    }

    /**
     * Joins the names and ages of a list of visitors into one string.
     *
     * @param visitors the visitors to list
     * @return the names with their ages, separated by commas
     */
    private static String namesAndAges(List<Visitor> visitors) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < visitors.size(); index++) {
            if (index > 0) {
                builder.append(", ");
            }
            builder.append(visitors.get(index).getName()).append(" (").append(visitors.get(index).getAge())
                    .append(")");
        }
        return builder.toString();
    }
}
