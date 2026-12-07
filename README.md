# PROG2004 Assessment 2 – Theme Park Attraction and Visitor Management System

A console-only Java program that models one day at a theme park: its people, its
attractions, their waiting lines, the visitors each one has served, the whole
collection of attractions, persistence to a text file, and attractions running
concurrently.

* Unit: PROG2004 Object Oriented Programming
* Assessment: 2 (Portfolio/programming, 60%, individual)
* Language / platform: Java 17, no external libraries
* Entry point: `src/AssignmentTwo.java` (`AssignmentTwo.main`)

---

## 1. How to compile and run

The project is a plain Java project: every file sits directly in `src/`, with no
package declaration and no build tool.

**From a terminal, in the project root (`A2-zli`):**

```powershell
javac -d out src\*.java
java -cp out AssignmentTwo
```

**In IntelliJ IDEA (recommended for the marker):** `File > Open`, select this
folder, then right-click `src` and choose `Mark Directory as > Sources Root`, and
run `AssignmentTwo`. The project SDK must be Java 17 or newer.

**In VS Code:** open the folder, install the "Extension Pack for Java", then run
the `main` method in `AssignmentTwo.java`.

Running the program writes two files into the working directory:

| File | Produced by | Purpose |
| --- | --- | --- |
| `park-backup.csv` | Part 7 | The park state that is saved and then restored |
| `park-backup-damaged.csv` | Part 7 | A hand-made file with deliberately broken lines, used to prove error handling |

The complete console transcript of a successful run is in
[`docs/sample-console-output.txt`](docs/sample-console-output.txt).

---

## 2. Project structure

| File | Responsibility | Part |
| --- | --- | --- |
| `Person.java` | Abstract base for all people. Owns the numeric-only id, name and age, and the only validation of them. | 1 |
| `Staff.java` | A person with a role, and the ability to inspect anything `Inspectable`. | 1, 2 |
| `Visitor.java` | A person with a ticket. `Comparable` (by age), `equals`/`hashCode` by id. | 1 |
| `Inspectable.java` | Interface: the reusable "can be inspected" contract shared by unrelated types. | 2 |
| `InspectionRecord.java` | Reusable inspection state, composed into `Ride` and `Toilet` instead of duplicated. | 2 |
| `Attraction.java` | Abstract core: identifier, name, waiting line, visit history, operator, batch size, cycle counter, the template-method `runCycle()`. | 2–5 |
| `Ride.java` | An attraction that can be inspected and only runs when someone is waiting. | 2, 5 |
| `Show.java` | An attraction that is not inspectable and performs even to an empty house. | 2, 5 |
| `Toilet.java` | A facility that is not an attraction but is inspectable. | 2 |
| `VisitorNameComparator.java` | `Comparator<Visitor>`: name, then id – the second, age-independent order. | 4 |
| `ThemePark.java` | The collection of attractions and staff, lookup by id, per-attraction and park-wide reports. | 6 |
| `ParkFileStore.java` | Saves and restores the whole park as one comma-separated text file, coping with missing and damaged data. | 7 |
| `VisitorTally.java` | The single, thread-safe park-wide total of visitors served. | 8 |
| `AttractionRunner.java` | The `Runnable` that runs one attraction's cycles on a worker thread. | 8 |
| `AssignmentTwo.java` | `main`, split into eight commented sections, one per part. | all |

---

## 3. What the demonstration shows

Each part builds its own objects, so the eight sections can be read (and marked)
independently.

1. **People** – staff and visitors are printed with every detail, invalid objects
   are rejected by the constructor, two objects for the same person compare equal,
   and visitors are sorted by age with `Collections.sort`.
2. **Attractions** – a ride, a show and a toilet are created; an operator is
   assigned, removed and re-assigned; a staff member inspects the ride and the
   toilet through the same contract and each object is shown closed while its
   inspection is underway.
3. **Waiting line** – five visitors join, the line is displayed, the next visitor
   is removed twice, the line is displayed again, and the empty-line case is shown.
4. **Visit history** – visitors are recorded (one of them twice), the history is
   searched, the count is reported, and it is displayed in service order, by age,
   and by name-then-id.
5. **Operating an attraction** – a ride runs two cycles, refuses a third because
   its line is empty, refuses when it has no operator, refuses while closed for an
   inspection, and runs again afterwards; a show performs to an empty house.
   Queue, history and cycle count are printed before and after.
6. **Managing the park** – three attractions are registered, a duplicate id is
   refused, one attraction is looked up by id (and a missing id is reported), each
   attraction's seat count is reported, and the park-wide distinct visitor count is
   reported.
7. **Backup and restore** – a park with queues, histories and operators is saved,
   restored into a fresh park and compared field by field; then a missing file and
   a deliberately damaged file are both handled without crashing.
8. **Concurrency** – three attractions run their cycles on a pool of three worker
   threads, each updating one shared park-wide total, and the program waits for all
   workers before reporting the final total.

---

## 4. Design decisions worth defending (and how they map to the rubric)

### Part 1 – people

* All fields are `private final`, so a `Person` can never be moved into an
  invalid state after construction; there are no setters at all.
* Validation lives once, in `Person`, and both subclasses inherit it.
* `toString()` delegates to an abstract `describe()`, so printing an object always
  shows all of its details.
* `Visitor` offers a second constructor that supplies the standard "Day Pass",
  which removes noise from the demonstration while keeping full control.
* `equals`/`hashCode` use the identifier only, which is what later lets a
  `List.contains` (Part 4) and a `HashSet` (Part 6) recognise the same person.
* `Visitor implements Comparable<Visitor>` orders by age, with the id as a
  tie-breaker, so ordering is a property of the class itself.

### Part 2 – attractions

* The shared state and behaviour are written once in the abstract `Attraction`.
  Its constructor is `protected` and the class is `abstract`, so no "generic
  attraction" can be created: the only way to get one is to choose `Ride` or
  `Show`.
* The identifier is a short `String` key (`"R-01"`), validated to letters, digits
  and hyphens only, and made unique by `ThemePark.register`.
* `runCycle()` is `final` in `Attraction` and calls the abstract
  `cycleRefusalReason()`, so the order of events is identical for every attraction
  while each kind supplies its own "may I run?" rule (template method).
* The operator link is a nullable reference with `assignOperator` /
  `removeOperator`, so it can be attached and detached and absence is easy to test.
* `Inspectable` is an interface, which is the Java mechanism for a contract shared
  by otherwise unrelated types; that is why `Ride` and `Toilet` can both be
  inspected while `Show` cannot even compile if it is offered to the inspector.
* The inspection state itself is *composed* into `Ride` and `Toilet` as an
  `InspectionRecord`, because a ride already spends its one superclass on
  `Attraction`. The result is reuse without an artificial inheritance link.

### Part 3 – the waiting line

A `Queue<Visitor>` (a `LinkedList`) is used: `add` appends at the back and `poll`
removes from the front, which is first-in-first-out by construction. A `List`
would allow serving out of order, an `ArrayList` would shift every element to
remove the head, a stack would serve the newest visitor first, and a `Set` would
lose both the order and the ability to hold the same visitor twice. There is no
cap, which a queue handles naturally.

### Part 4 – the visit history

* The history is an `ArrayList<Visitor>`: unbounded, in service order, and able to
  hold the same visitor more than once (one person can ride twice).
* `hasServed` uses `List.contains`, which relies on `Visitor.equals` (identifier
  equality), so a brand-new object describing the same person is still found.
* Ordering by age reuses `Comparable` via `Collections.sort`; ordering by name
  needs a separate mechanism because it is independent of age, so
  `VisitorNameComparator` compares name first and id second to break ties.
* Sorting is applied to a *copy*, so the stored history keeps its service order.

### Part 5 – operating an attraction

`Attraction.runCycle()` is the single place where a cycle happens: it refuses
without an operator, asks the subclass whether this kind may run, takes at most
`visitorsPerCycle` visitors from the front of the line, moves them into the
history, increments the counter and reports everything. `Ride.cycleRefusalReason`
returns a reason when the line is empty or the ride is closed for inspection;
`Show.cycleRefusalReason` returns `null` because a performance goes ahead anyway.
The batch size is stored per attraction, and the number of cycles is stored on the
attraction for the day's reporting.

### Part 6 – managing the park

* Attractions are keyed by id in a `LinkedHashMap`, so lookup is a single step
  (no scan) while reports keep a stable, readable registration order.
* Staff are held the same way, which lets the backup file refer to an operator by
  id instead of copying the person into every record.
* Distinct visitors are counted with a `HashSet<Visitor>`: a set enforces the
  uniqueness that "the same visitor counts once" requires, and it works because
  `Visitor` defines `equals`/`hashCode` by id. Seats, by contrast, are the
  history sizes, where repeats legitimately count again.

### Part 7 – backup and restore

* One text file, one record per line, comma separated, with the record type first:
  `PARK`, `STAFF`, `ATTRACTION`, `OPERATOR`, `WAITING`, `HISTORY`. The unique id
  from Part 2 is what ties the records back together.
* Every stream is opened in a **try-with-resources** block, so the file is always
  closed, whether the operation succeeds or throws.
* A missing or unreadable file is reported and `null` is returned, meaning "nothing
  was restored, keep what you had".
* A malformed line is reported with its line number and skipped, so one bad record
  does not cost the rest of the park. This covers too few fields, a non-numeric
  age, an unknown attraction kind and an unknown record type.
* Validation happens where the objects are rebuilt, so a restored park can only
  contain valid objects; a record that would create an invalid object is skipped
  with an explanation.

### Part 8 – concurrency

* `AttractionRunner` implements `Runnable` and is handed to an
  `ExecutorService` created with `Executors.newFixedThreadPool(3)`.
* `shutdown()` followed by `awaitTermination(...)` waits for every worker to
  finish before the final total is reported (a pool is exactly the "ready-made way
  to hand work to worker threads and wait for them all" the brief asks about).
* The park-wide total is an `AtomicInteger` inside `VisitorTally`. A plain `int`
  would lose updates, because read-add-write is three steps and two threads can
  read the same old value; `addAndGet` makes the whole operation indivisible.
* Each attraction is touched by exactly one thread, so the attraction's own
  collections need no synchronisation. The only shared state is the tally.
* A cycle's multi-line report is printed while holding one shared console lock, so
  concurrent attractions produce readable blocks while still running at the same
  time.

---

## 5. Collections used, and why

| Collection | Where | Why this one |
| --- | --- | --- |
| `Queue` (`LinkedList`) | `Attraction.waitingLine` | FIFO waiting line; O(1) add at the back and remove at the front; no cap |
| `ArrayList` | `Attraction.visitHistory` | Unbounded, keeps service order, duplicates allowed, index access for reports |
| `List` + `Collections.sort` | history copies | Natural ordering (`Comparable`) or a supplied `Comparator` |
| `Comparable<Visitor>` | `Visitor` | Age order belongs to the visitor itself |
| `Comparator<Visitor>` | `VisitorNameComparator` | A second order that must not change the visitor class |
| `LinkedHashMap` | `ThemePark` attractions and staff | O(1) lookup by key, plus a stable, readable order |
| `HashSet` | `ThemePark.countDistinctVisitors` | Uniqueness by `equals`/`hashCode`, so a repeat visitor counts once |
| `AtomicInteger` | `VisitorTally` | A shared counter updated by several threads without losing updates |
| `ExecutorService` | Part 8 | A pool of worker threads plus a way to wait for all of them |

---

## 6. The four pillars, as used here

| Pillar | Where |
| --- | --- |
| **Abstraction** | `Person` and `Attraction` expose behaviour (`describe`, `runCycle`) without exposing how the state is stored; `Inspectable` describes only what any inspectable thing can promise |
| **Encapsulation** | `private final` fields, no setters, validation in constructors, `Collections.unmodifiable…` views of queues and histories |
| **Inheritance** | `Staff` and `Visitor` extend `Person`; `Ride` and `Show` extend `Attraction` |
| **Polymorphism** | `List<Visitor>` sorted through `Comparable`; `Attraction` references that run as rides or shows; `Staff.performInspection` accepting any `Inspectable` |

---

## 7. Submission checklist

* [ ] Rename the project folder to `A2-<your MySCU username>` (for example
      `A2-zli`) **and** the zip accordingly: `A2-<username>.zip`.
* [ ] Zip the project (source files, README, docs) and upload it to MySCU.
* [ ] Create a GitHub repository, commit this project, and invite your tutor and
      unit assessor as collaborators. Commit regularly with descriptive messages –
      the history itself is marked.
* [ ] Record the short video (maximum 5 minutes) and put the OneDrive link in the
      MySCU submission comments. [`docs/DESIGN-NOTES.md`](docs/DESIGN-NOTES.md)
      contains a timed plan for it.
* [ ] Produce the WakaTime report (`A2-<username>-WakaTime.png`, `.jpg` or `.pdf`)
      and attach it.
* [ ] Add the GenAI declaration to the comments (see below).

### GenAI declaration

This assessment is classified as **GenAI use Level 2**, which permits GenAI for
researching ideas, learning and debugging, but not for writing the solution code
or its comments. Whatever you used, you must include **one** of the two statements
from the brief. If you used a tool in the permitted way, the declaration is
roughly:

> I acknowledge that I have used Generative AI tools to complete this assessment
> in accordance with the conditions outlined in the Assessment Brief. I used
> *[tool name]* to *[brief description of the permitted use]*.

If you did not use GenAI at all, use:

> I acknowledge that I have not knowingly used GenAI to complete this assessment.

You must also be able to explain and defend every line in the video and, if asked,
in an interview. Read [`docs/DESIGN-NOTES.md`](docs/DESIGN-NOTES.md) before
recording: it explains the reasoning behind each class so that the explanation is
yours, in your own words.
