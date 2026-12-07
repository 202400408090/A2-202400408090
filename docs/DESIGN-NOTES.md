# Design notes and a five-minute video plan

This document explains *why* the solution is built the way it is, so that the
recorded explanation is accurate and can be delivered in the student's own words.
It is also a revision aid: every claim below can be checked in the code at the
file and line reference given.

---

## 1. The one-sentence design

> A person hierarchy captures the park's people, an abstract `Attraction` captures
> everything every attraction shares while each concrete kind supplies its own rule,
> a `ThemePark` maps identifiers to attractions for instant lookup, and small
> collaborating classes add inspection, persistence and concurrency without
> polluting the model.

---

## 2. Video plan (maximum 5 minutes)

| Time | Show | Say |
| --- | --- | --- |
| 0:00–0:25 | `AssignmentTwo.main` | "One console program, eight sections, one per part of the brief. Each section builds its own objects and prints what it does, because the console is the only view into the system." |
| 0:25–1:00 | `Person`, `Visitor`, `Staff` | "Four pillars, first one: abstraction and encapsulation. All fields are private and final, validation happens once in `Person`, and there is no setter, so an invalid person can never exist. `toString` delegates to an abstract `describe`, so every subclass prints all of its details." |
| 1:00–1:35 | `Attraction` (fields), `Ride`, `Show` | "Inheritance: the shared core – id, name, queue, history, operator, batch size, cycle count – is written once in the abstract parent. The constructor is protected and the class abstract, so nobody can create a generic attraction." |
| 1:35–2:10 | `Attraction.runCycle` (line 480), `Ride.cycleRefusalReason` (52), `Show.cycleRefusalReason` (47) | "Template method: `runCycle` is final and fixes the sequence – operator, permission, take from the front, record, count, report. Each subclass answers one question: may I run? A ride refuses when its line is empty or it is closed for inspection; a show never refuses once it has an operator." |
| 2:10–2:40 | `Attraction.waitingLine` (86), `visitHistory` (89) | "Collections, first two: the line is a `Queue` backed by a `LinkedList`, so first-in-first-out is structural rather than a convention. The history is an `ArrayList`, because it must grow without limit and must be able to hold the same visitor twice." |
| 2:40–3:05 | `Visitor.compareTo` (102), `VisitorNameComparator` (18) | "Two orders. Age is the visitor's natural order, so `Visitor` implements `Comparable`. Name-then-id is independent of age, so it is a separate `Comparator` – the second attribute breaks ties for two visitors with the same name." |
| 3:05–3:35 | `Inspectable`, `Staff.performInspection` (72), `Ride`/`Toilet`, `InspectionRecord` | "Polymorphism across unrelated types: a ride and a toilet share no ancestor, so they share an interface instead. `performInspection` accepts anything inspectable and closes it for the duration of the check. The state is a composed `InspectionRecord`, because a ride's one superclass is already used by `Attraction`." |
| 3:35–4:00 | `Visitor.equals` (119), `ThemePark.countDistinctVisitors` (217) | "Identity is the id, so `equals` and `hashCode` agree. That is what lets a `HashSet` count ten seats as seven people, and the same person is never counted twice." |
| 4:00–4:20 | `ThemePark.attractionsById` (45), `register` (122), `findAttraction` (149) | "A `LinkedHashMap` keyed by id gives constant-time lookup instead of a scan, and keeps registration order so reports read the same every run. Duplicate ids are refused because the id is the key." |
| 4:20–4:45 | `ParkFileStore.save` (76), `load` (182) | "Persistence: one record per line, type first, values comma separated, tied together by the same ids. Every stream is try-with-resources. A missing file is reported and nothing is restored; a damaged line is reported with its line number and skipped, so one bad record does not cost the rest of the park." |
| 4:45–5:00 | Part 8 console section, `VisitorTally` (35), `AttractionRunner.run` (48) | "Concurrency: a fixed thread pool runs three attractions at once, `shutdown` plus `awaitTermination` waits for all of them, and the shared total is an `AtomicInteger`, so no update can be lost – the tally and the sum of the histories always agree." |

If time runs short, drop the ordering segment (2:40–3:05) first; the rubric
weights Part 5, Part 7 and Part 8 above Part 4.

---

## 3. Answers to the questions the brief plants

These are the "design considerations" the brief lists under each part. Being able
to answer one sentence per question is the quickest way to score well in the video
and in any interview.

### Part 1

**How do you provide controlled access to the data?**
Private final fields with no setters; every value is checked in the constructor, so
the only way to hold a different value is to build a new, valid object.

**How does printing show all details?**
`toString()` returns `describe()`; `describe()` is abstract, and each subclass
prints its shared fields through `basicDetails()` plus its own.

**Is a second constructor worthwhile?**
Yes: the standard "Day Pass" is by far the common case, so the short form removes
noise from the demonstration while the long form keeps full control.

**What makes two visitors the same, and where is that expressed?**
The numeric identifier. It is expressed in `Visitor.equals` and `hashCode`, so both
`List.contains` and `HashSet` recognise one person across different objects.

**How can visitors be ordered by age directly in the class?**
`Visitor implements Comparable<Visitor>`; `compareTo` compares age and then id.

### Part 2

**Where does shared attraction state live, and how is a generic attraction prevented?**
In the abstract `Attraction`; its constructor is `protected` and the class is
`abstract`, so only a concrete kind can be instantiated.

**What form should the identifier take, and where should it live?**
A short validated `String` key such as `"R-01"`, stored on `Attraction` and used as
the key of the park's map in Part 6. Hyphens and digits are allowed but commas are
not, because the id is written into a comma-separated file in Part 7.

**How can the shared machinery live in one place while each kind supplies its own cycle rule?**
`runCycle` is final in the parent and calls the abstract `cycleRefusalReason()`.

**How is the link to a staff member modelled so it can be assigned or removed?**
A nullable `operator` reference with `assignOperator` and `removeOperator`, so
"no operator" is a normal, testable state.

**What does Java provide for a reusable contract between unrelated types?**
An interface – `Inspectable`. A ride uses it through `implements`, a toilet too, and
`Staff.performInspection` depends only on the interface.

**What belongs in the contract?**
Only what any inspectable thing can promise: label, status, closed/not closed,
begin, record a result, end. No waiting line, no capacity, no cycle rule.

### Part 3

**Which structure models the line, and why is it better than the alternatives?**
`Queue`, backed by `LinkedList`: FIFO by construction, O(1) at both ends, no cap.
A list permits out-of-order removal, an `ArrayList` shifts on removal from the head,
a stack serves the newest first, and a set loses order and duplicates.

**How do you display the line in order?**
For-each over the queue, numbering each element as it is printed.

**What feedback when an operation cannot be performed?**
Every method logs the success or the reason for failure ("cannot serve anyone: the
waiting line is empty"), so the console tells the whole story.

### Part 4

**Which collection for the history, and why that one?**
`ArrayList`: unbounded, insertion ordered, duplicates allowed.

**What is the idiomatic traversal?**
An enhanced for loop (for-each) over the collection.

**How do you tell whether a visitor already appears?**
`List.contains`, which uses `Visitor.equals` (identifier equality).

**What mechanism for the second, age-independent order?**
`Comparator<Visitor>` – `VisitorNameComparator`, comparing name and then id.

### Part 5

**How does "run a cycle" differ, and how is that structured?**
Ride: only with an operator, someone waiting, and not closed. Show: with an
operator, regardless of the queue. The skeleton is the final `runCycle`; the
difference is the subclass override of `cycleRefusalReason`.

**Where does the number of visitors per cycle live?**
On the attraction itself (`visitorsPerCycle`), supplied by each concrete kind.

**How do the Part 3 line and Part 4 history work together in one cycle?**
`runCycle` polls from the front of the queue and appends to the history in the same
loop, so a visitor is never in both or in neither.

**Does the demonstration exercise both success and refusal?**
Yes: empty line, no operator and closed-for-inspection refusals, plus successful
cycles and a show performing to an empty house.

### Part 6

**Which structure associates an id with its attraction for single-step lookup?**
`Map` – specifically `LinkedHashMap<String, Attraction>`, giving hashing plus a
stable order.

**Which collection unites visitors without duplicates?**
`HashSet<Visitor>`, which works because `Visitor` defines `equals`/`hashCode`.

**What must be true of the visitor class for that to work?**
Equal ids must produce equal hash codes and equal objects – the `equals`/`hashCode`
contract.

**Which collections preserve order, which enforce uniqueness, which look up by key?**
`Queue` and `List` preserve order; `Set` enforces uniqueness; `Map` looks up by key;
`LinkedHashMap` does the last while remembering insertion order.

### Part 7

**How are checked IO failures handled rather than crashing the program?**
Try-with-resources for every stream, with the `IOException` caught and reported;
loading returns `null` for a whole-file failure and skips individual bad lines.

**What should happen for a missing file or a bad line?**
Missing file: report it and change nothing. Bad line: report the line number, skip
that record, keep restoring the rest.

**How are file and resources always closed?**
Try-with-resources closes them on both the normal and the exceptional path.

**What messages confirm success or explain failure?**
`SAVE SUCCEEDED … N records`, `SAVE FAILED …`, `RESTORE FINISHED … N damaged
records skipped`, `RESTORE FAILED: there is no file called …`.

### Part 8

**How do several attractions run at the same time?**
One `Runnable` (`AttractionRunner`) per attraction, submitted to an
`ExecutorService` created by `Executors.newFixedThreadPool(3)`.

**How does the main thread wait for all of them?**
`shutdown()` then `awaitTermination(...)`, which returns when every worker has
finished or the timeout expires.

**What can go wrong with the shared total, and how is it made correct?**
A lost update from a non-atomic read-add-write. `AtomicInteger.addAndGet` makes the
update indivisible, so the final count always equals the sum of the histories.

**Is there a ready-made way to hand work to a pool and wait for it all?**
Yes – the `ExecutorService` itself (`submit` plus `shutdown`/`awaitTermination`, or
`invokeAll` for a list of tasks at once).

---

## 4. Likely viva questions, with short answers

* **Why is `runCycle` final?** So no subclass can change the order of events; only
  the "may I run?" step varies.
* **Why is `Attraction` abstract rather than an interface?** It holds real state
  (queue, history, operator, counters) that every attraction shares; an interface
  cannot hold that state, and it would force duplication in both kinds.
* **Why not put `Inspectable` on `Attraction`?** A show would then be inspectable,
  and the brief explicitly says a show need not be; also future car parks and
  first-aid stations are not attractions at all.
* **Why is `InspectionRecord` a separate class?** Java has single inheritance: a
  ride already extends `Attraction`, so the inspection state is composed instead of
  inherited, which also avoids duplicating it in `Toilet`.
* **Why `LinkedList` rather than `ArrayDeque` for the queue?** `LinkedList`
  implements `Queue` directly and makes the FIFO intent obvious; `ArrayDeque` would
  also work and would be faster in practice. Either is defensible as long as the
  type is declared as `Queue`.
* **Why store staff in the park at all?** So the backup can refer to an operator by
  identifier and restore the same person rather than a copy.
* **Why is the history sorted on a copy?** Sorting the history itself would destroy
  the service order that Part 4 must also display.
* **Why does `save` return a boolean?** So the caller can tell the difference
  between a complete save and a failure, and report it.
* **What happens if two attractions share an operator id after a restore?** The
  park keeps one `Staff` object per id, and both attractions point at it, exactly as
  they did before saving.
* **Would `HashMap` be wrong in Part 6?** Not wrong, but its iteration order changes
  between runs, which would make the reports (and the marker's reading of them)
  unstable; `LinkedHashMap` keeps registration order.
