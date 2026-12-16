# Urban Wildlife Rescue Coordination System

- **Module:** CM2601 – Object Oriented Development (2026/2027, Semester 1)
- **Student Name:** Rumin De Zoysa
- **RGU Student ID:** 2609812
- **Java Version:** Java 21 (JDK 21, standard library + JUnit 5 in `lib/`)

---

## Project Overview
A console-based Java Object-Oriented application for coordinating urban wildlife rescues. It supports reporting emergencies (`UC01`), automated four-factor priority assessment (`UC02`), priority-ordered incident viewing (`UC03`), rescue team registration (`UC04`), compatibility and workload-ranked team search (`UC05`), validated team assignment (`UC06`), status lifecycle tracking with automatic team release (`UC07`), formatted rescue report generation (`UC08`), and multithreaded intake, priority scoring, and team search (`Option 8`).

## Project Structure
```text
UrbanWildlifeRescue/
├── data/
│   ├── teams.csv                 # Registered rescue teams
│   ├── incidents.csv             # Recorded wildlife rescue incidents
│   └── incoming_reports.csv      # Batch incoming reports for concurrency simulation
├── lib/                          # JUnit 5 JAR dependencies (offline-ready)
├── reports/                      # Generated timestamped plain-text rescue reports (UC08)
├── src/wildlife/
│   ├── app/                      # Main, ConsoleMenu, InputHelper
│   ├── concurrency/              # ConcurrencySimulator, IncidentIntakeTask, PriorityCalculationTask, TeamSearchTask
│   ├── exception/                # RescueSystemException + 8 custom checked domain exceptions
│   ├── io/                       # FileManager (CSV load/save, bad-row skipping, report generation)
│   ├── model/                    # Animal (abstract), Bird, Reptile, Mammal, AnimalFactory, CsvRecord,
│   │                             # RescueIncident, RescueTeam, Equipment, RescueCoordinator, StatusUpdate, enums
│   └── service/                  # PriorityCalculator, TeamMatcher, IncidentManager
├── test/wildlife/                # JUnit 5 test suite (11 tests across 3 classes)
└── README.md
```

## Key OOP & Concurrency Features
- **Inheritance & Polymorphism:** Abstract `Animal` hierarchy (`Bird`, `Reptile`, `Mammal`) created via `AnimalFactory`, plus `CsvRecord` interface realised by `RescueIncident` and `RescueTeam`.
- **Composition & Aggregation:** `RescueIncident` owns `StatusUpdate` entries via a package-private constructor (`~StatusUpdate`); `RescueTeam` aggregates `Equipment`; `IncidentManager` aggregates incidents and teams.
- **Exception Handling:** Custom checked `RescueSystemException` hierarchy covering all 9 edge cases (`InvalidAnimalTypeException`, `InvalidPriorityDataException`, `MissingLocationException`, `InvalidTeamException`, `DuplicateIdException`, `InvalidCsvDataException`, `TeamUnavailableException`, `MissingEquipmentException`, plus `IOException`).
- **Multithreading:** `AtomicInteger` incident IDs, stateless `PriorityCalculator`, fine-grained locks in `IncidentManager`, and `{synchronized}` capacity control in `RescueTeam.assignIncident()` / `releaseIncident()`.

## How to Run (IntelliJ IDEA)
1. Unzip `2609812.zip` and open the `UrbanWildlifeRescue` folder in IntelliJ IDEA.
2. Confirm Project SDK is **Java 21** (`File → Project Structure → Project → SDK`).
3. Confirm `src` is marked **Sources Root**, `test` is marked **Test Sources Root**, and `lib/` JARs are added as a library (pre-configured in `UrbanWildlifeRescue.iml`).
4. Run `src/wildlife/app/Main.java` to launch the interactive console menu (`Options 0–8`).
5. Right-click `test/wildlife` → **Run 'Tests in wildlife'** to execute all 11 JUnit 5 tests.