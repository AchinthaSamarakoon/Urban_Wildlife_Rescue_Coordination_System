# Urban Wildlife Rescue Coordination System

**Module:** CM2601 Object Oriented Development
**Student:** [RGU ID]
**Language:** Java (console application, Maven project)

## 1. About the project
A console application that helps an organisation coordinate urban wildlife rescues. Members of the public or staff report injured, trapped or abandoned animals. The system works out a priority for each incident (Critical, High, Medium or Low), finds suitable rescue teams, lets the coordinator assign a team, tracks the incident until it is completed, and saves everything to CSV files.

## 2. Users and what each can do
| User | Menu options |
|---|---|
| Reporter | Report a new incident |
| Rescue Team | View incidents (grouped by status), view pending incidents, view teams, view report, mark an incident as completed |
| Rescue Coordinator | Report, view, edit and assign incidents, mark incidents as completed, add and delete teams, view reports, run concurrent operations |

Every menu has "0. Back to login". Choosing "0. Save and exit" on the login screen saves all data and ends the program.

## 3. Features
- Incident reporting with validation of every input (animal type, condition, location, number of animals, immediate danger, special requirements).
- Automatic priority scoring: condition, immediate danger, number of animals and location risk give a score from which the level is set.
- Incidents sorted by urgency: priority level, then score, then the earlier report time.
- Rescue team profiles: members, animal categories, skills, equipment, maximum simultaneous incidents and status.
- Team matching by animal type, required equipment, availability and free capacity (least busy team first).
- Incident lifecycle: Assignment_Pending, Assigned, Completed. An incident stays pending when no suitable team is available.
- Reports of pending, assigned and completed incidents with totals.
- CSV file handling with `BufferedReader` and `BufferedWriter`. Data is loaded at startup and saved after every change.
- Custom exceptions for invalid data, missing information, unavailable teams and file problems.
- Concurrency: process a batch of reports at the same time, recalculate priorities, and search teams for pending incidents, using threads.
- JUnit 5 unit tests.

## 4. Requirements
- JDK matching `pom.xml` (the project is set to Java 26). If you use another JDK, change `maven.compiler.source` and `maven.compiler.target` in `pom.xml` to that version.
- Maven (built into IntelliJ IDEA).
- JUnit 5 is downloaded automatically by Maven.

## 5. How to run
**In IntelliJ IDEA**
1. Open the project folder (the one that contains `pom.xml`).
2. Wait for Maven to finish loading, or click the Maven refresh icon.
3. Run `src/main/java/wild_life_rescue/Main.java`.

The program reads `data/incidents.csv` and `data/teams.csv` using relative paths, so it must be started from the project root folder (IntelliJ does this by default).

**From a terminal**
```
mvn compile
java -cp target/classes wild_life_rescue.Main
```
Run these commands from the project root.

## 6. How to run the tests
- In IntelliJ: right-click `src/test/java` and choose Run 'All Tests'.
- With Maven: `mvn test`

## 7. Project structure
```
Urban Wildlife Rescue Coordination System
├── pom.xml
├── README.md
├── data
│   ├── incidents.csv
│   └── teams.csv
└── src
    ├── main
    │   └── java
    │       └── wild_life_rescue
    │           ├── Main.java
    │           ├── model
    │           │   ├── Person.java              (abstract)
    │           │   ├── Reporter.java
    │           │   ├── RescueCoordinator.java
    │           │   ├── TeamMember.java
    │           │   ├── Animal.java
    │           │   ├── Equipment.java
    │           │   ├── RescueIncident.java
    │           │   ├── RescueTeam.java
    │           │   ├── AnimalType.java          (enum)
    │           │   ├── AnimalCondition.java     (enum)
    │           │   ├── PriorityLevel.java       (enum)
    │           │   ├── IncidentStatus.java      (enum)
    │           │   └── TeamStatus.java          (enum)
    │           ├── service
    │           │   ├── IncidentManager.java
    │           │   ├── PriorityCalculator.java
    │           │   ├── TeamMatcher.java
    │           │   └── Validator.java
    │           ├── io
    │           │   └── FileManager.java
    │           ├── ui
    │           │   ├── MainMenu.java
    │           │   ├── IncidentMenu.java
    │           │   ├── TeamMenu.java
    │           │   ├── ReportMenu.java
    │           │   ├── ConcurrencyMenu.java
    │           │   ├── InputReader.java
    │           │   └── ConsolePrinter.java
    │           ├── concurrent
    │           │   ├── IncidentIntakeWorker.java
    │           │   ├── PriorityTask.java
    │           │   └── TeamSearchTask.java
    │           └── exception
    │               ├── RescueSystemException.java
    │               ├── DuplicateIncidentException.java
    │               ├── FileOperationException.java
    │               ├── InvalidAnimalTypeException.java
    │               ├── InvalidCsvDataException.java
    │               ├── InvalidPriorityException.java
    │               ├── InvalidTeamInfoException.java
    │               ├── MissingEquipmentException.java
    │               ├── MissingLocationException.java
    │               └── TeamUnavailableException.java
    └── test
        └── java
            └── wild_life_rescue
                ├── model
                │   ├── RescueIncidentTest.java
                │   └── RescueTeamTest.java
                ├── service
                │   ├── ValidatorTest.java
                │   ├── PriorityCalculatorTest.java
                │   ├── TeamMatcherTest.java
                │   └── IncidentManagerTest.java
                ├── io
                │   └── FileManagerTest.java
                └── concurrent
                    └── IncidentIntakeWorkerTest.java
```

## 8. Object-oriented design
- **Encapsulation:** all fields are private and accessed through getters and setters. Each model class converts itself to a CSV line with `toCsvFormat()`, and `FileManager` only does the file reading and writing.
- **Inheritance and abstraction:** `Person` is abstract. `Reporter`, `RescueCoordinator` and `TeamMember` extend it and override `getRole()`.
- **Polymorphism:** the overridden `getRole()` method, and `RescueIncident` implementing `Comparable<RescueIncident>` so incidents can be sorted by urgency.
- **Composition and aggregation:** `RescueIncident` has an `Animal`. `RescueTeam` has `TeamMember` and `Equipment` objects. `IncidentManager` manages incidents and teams, and uses `PriorityCalculator` and `TeamMatcher`.
- **Separation of concerns:** model, service (business logic), io (files), ui (menus) and concurrent packages.
- **Enums:** `AnimalType`, `AnimalCondition`, `PriorityLevel`, `IncidentStatus` and `TeamStatus`.

## 9. Priority scoring
| Factor | Points |
|---|---|
| Condition: Injured / Trapped / Abandoned | 30 / 25 / 15 |
| Immediate danger | 30 |
| Number of animals: 5 or more / 2 or more / 1 | 20 / 10 / 5 |
| Location: high-risk word (highway, road, rooftop, river, drain, railway, construction) | 20 |
| Location: medium-risk word (tree, building, canal, fence, market) | 10 |

Score 70 or more is Critical, 50 or more High, 30 or more Medium, and anything lower is Low.

## 10. Exception handling
All custom exceptions extend `RescueSystemException`: `InvalidAnimalTypeException`, `InvalidPriorityException`, `MissingLocationException`, `InvalidTeamInfoException`, `MissingEquipmentException`, `TeamUnavailableException`, `DuplicateIncidentException`, `InvalidCsvDataException` and `FileOperationException`. Menus catch them, show a clear message and ask again, so the program does not crash on bad input.

## 11. Concurrency
`ConcurrencyMenu` starts one thread per job using `Runnable` classes and waits for them with `join()`.
1. Process a batch of reports at once (`IncidentIntakeWorker`). Validation runs in parallel, and saving the incident is done inside `synchronized (manager)` to avoid a race condition.
2. Recalculate priorities of pending incidents (`PriorityTask`).
3. Search teams for pending incidents (`TeamSearchTask`).

## 12. CSV file format
Both files have a header row. Columns are separated by commas. Inside a column, items are separated by `;` and the parts of one item by `|`. Because of this, the characters `,` `;` and `|` are not accepted in text input.

**teams.csv:** `teamId, members, animalCategories, skills, equipment, maxIncidents, status`
Example: `T001,Nimal Perera|0771234567|Leader;Kamal Silva|0779876543|Medic,Bird;Mammal,climbing;netting,E001|climbing equipment;E002|animal carrier,2,Available`

**incidents.csv:** `incidentId, animalType, condition, location, numberOfAnimals, immediateDanger, specialRequirements, reporterName, reporterContact, reporterType, priorityScore, priorityLevel, status, assignedTeamId, reportedAt`

Equipment is stored with its team in `teams.csv`, because a team owns its equipment.

## 13. Assumptions
- The CSV files follow the format above. Files edited by hand must keep it.
- Equipment needed for an incident is taken from the special requirements text.
- A team's status is Assigned while it has at least one active incident, and Available again when all its incidents are completed.
- There is no password login. The user chooses their role at the start.
- All data is saved when the user exits from the login screen and after every change.
