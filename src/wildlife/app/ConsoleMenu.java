
package wildlife.app;

import wildlife.concurrency.ConcurrencySimulator;
import wildlife.exception.DuplicateIdException;
import wildlife.exception.InvalidAnimalTypeException;
import wildlife.exception.InvalidPriorityDataException;
import wildlife.exception.InvalidTeamException;
import wildlife.exception.MissingEquipmentException;
import wildlife.exception.MissingLocationException;
import wildlife.exception.TeamUnavailableException;
import wildlife.io.FileManager;
import wildlife.model.AnimalCondition;
import wildlife.model.Equipment;
import wildlife.model.IncidentStatus;
import wildlife.model.RescueCoordinator;
import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;
import wildlife.model.StatusUpdate;
import wildlife.service.IncidentManager;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Interactive console menu implementing all 8 Use Cases (UC01-UC08) plus
 * the Concurrency Simulation demo (Brief Section 7).
 */
public class ConsoleMenu {
    private static final String TEAMS_CSV = "data/teams.csv";
    private static final String INCIDENTS_CSV = "data/incidents.csv";
    private static final String INCOMING_CSV = "data/incoming_reports.csv";

    private final IncidentManager manager;
    private final FileManager fileManager;
    private final RescueCoordinator coordinator;
    private final ConcurrencySimulator simulator;
    private final InputHelper input;

    public ConsoleMenu(IncidentManager manager, FileManager fileManager, RescueCoordinator coordinator) {
        this.manager = manager;
        this.fileManager = fileManager;
        this.coordinator = coordinator;
        this.simulator = new ConcurrencySimulator();
        this.input = new InputHelper(new Scanner(System.in));
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = input.readIntInRange("Select an option (0-8): ", 0, 8);
            switch (choice) {
                case 1: handleReportIncident(); break;
                case 2: handleViewIncidents(); break;
                case 3: handleRegisterTeam(); break;
                case 4: handleSearchAvailableTeams(); break;
                case 5: handleAssignRescueTeam(); break;
                case 6: handleUpdateIncidentStatus(); break;
                case 7: handleGenerateRescueReport(); break;
                case 8: handleConcurrencyDemo(); break;
                case 0:
                    saveAllData();
                    System.out.println("All changes saved. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=======================================================");
        System.out.println("     URBAN WILDLIFE RESCUE COORDINATION SYSTEM");
        System.out.println("     Coordinator: " + coordinator);
        System.out.println("=======================================================");
        System.out.println("  1. Report Incident               (UC01 + UC02)");
        System.out.println("  2. View Incidents by Priority    (UC03)");
        System.out.println("  3. Register Rescue Team          (UC04)");
        System.out.println("  4. Search Available Teams        (UC05)");
        System.out.println("  5. Assign Rescue Team            (UC06)");
        System.out.println("  6. Update Incident Status        (UC07)");
        System.out.println("  7. Generate Rescue Report        (UC08)");
        System.out.println("  8. Run Concurrency Simulation    (Multithreading)");
        System.out.println("  0. Save & Exit");
        System.out.println("-------------------------------------------------------");
    }

    /** UC01 + UC02: Report a new wildlife incident and assess its priority. */
    private void handleReportIncident() {
        System.out.println("\n--- Report New Wildlife Incident ---");
        String animalType = input.readLine("Animal type (Bird / Reptile / Mammal): ");
        String species = input.readLine("Species (e.g., Barn Owl, Rat Snake, Palm Civet): ");
        String conditionRaw = input.readLine("Condition (Injured / Trapped / Displaced / Abandoned): ");
        String location = input.readLine("Approximate location (e.g., Main Highway, City Park): ");
        int count = input.readIntInRange("Number of animals involved: ", -10, 500);
        boolean danger = input.readYesNo("Is the animal in immediate danger?");
        List<String> requirements = input.readCommaList(
                "Special requirements (comma-separated, e.g., Climbing Equipment, Animal Carrier, or leave blank): ");
        String contact = input.readLine("Reporter contact details: ");

        try {
            AnimalCondition condition = AnimalCondition.fromString(conditionRaw);
            // [2] Delegate creation + priority assessment to IncidentManager
            RescueIncident incident = manager.reportIncident(
                    animalType, species, condition, location, count, danger, requirements, contact
            );
            // [6] Persist immediately to CSV
            fileManager.saveIncidents(INCIDENTS_CSV, manager.getAllIncidents());

            System.out.println("\nIncident reported successfully!");
            System.out.println("  Incident ID   : " + incident.getIncidentId());
            System.out.println("  Animal        : " + incident.getAnimal());
            System.out.println("  Priority      : " + incident.getPriorityLevel()
                    + " (Score: " + incident.getPriorityScore() + "/100)");
            System.out.println("  Status        : " + incident.getStatus());
            System.out.println("  Handling Note : " + incident.getAnimal().getHandlingNote());
        } catch (InvalidAnimalTypeException | MissingLocationException
                 | InvalidPriorityDataException | DuplicateIdException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[File Write Error] Incident recorded in memory, but failed to save CSV: " + e.getMessage());
        }
    }

    /** UC03: Display all incidents ordered by priority, then inspect one by ID. */
    private void handleViewIncidents() {
        System.out.println("\n--- Incidents Ordered by Priority (Critical First) ---");
        List<RescueIncident> sorted = manager.getIncidentsSortedByPriority();
        if (sorted.isEmpty()) {
            System.out.println("No incidents recorded yet.");
            return;
        }
        for (RescueIncident inc : sorted) {
            System.out.println("  " + inc);
        }

        String id = input.readLine("\nEnter Incident ID for full details (or press Enter to go back): ");
        if (id.isEmpty()) return;

        RescueIncident found = manager.getIncidentById(id);
        if (found == null) {
            System.out.println("No such incident found with ID '" + id + "'.");
            return;
        }
        printIncidentDetails(found);
    }

    private void printIncidentDetails(RescueIncident inc) {
        System.out.println("\n--- Incident Details: " + inc.getIncidentId() + " ---");
        System.out.println("  Animal              : " + inc.getAnimal());
        System.out.println("  Required Skill      : " + inc.getAnimal().getRequiredSkill());
        System.out.println("  Handling Note       : " + inc.getAnimal().getHandlingNote());
        System.out.println("  Condition           : " + inc.getCondition());
        System.out.println("  Location            : " + inc.getLocation());
        System.out.println("  Animals Involved    : " + inc.getAnimalCount());
        System.out.println("  Immediate Danger    : " + (inc.isImmediateDanger() ? "Yes" : "No"));
        System.out.println("  Special Requirements: " + (inc.getSpecialRequirements().isEmpty()
                ? "None" : String.join(", ", inc.getSpecialRequirements())));
        System.out.println("  Reporter Contact    : " + inc.getReporterContact());
        System.out.println("  Priority            : " + inc.getPriorityLevel() + " (" + inc.getPriorityScore() + "/100)");
        System.out.println("  Status              : " + inc.getStatus());
        System.out.println("  Assigned Team       : " + (inc.getAssignedTeam() == null
                ? "Unassigned" : inc.getAssignedTeam().getTeamId()));
        System.out.println("  Status History:");
        for (StatusUpdate update : inc.getStatusHistory()) {
            System.out.println("    " + update);
        }
    }

    /** UC04: Register a new rescue team profile. */
    private void handleRegisterTeam() {
        System.out.println("\n--- Register New Rescue Team ---");
        String teamId = input.readLine("Team ID (e.g., T06): ").toUpperCase();
        List<String> members = input.readCommaList("Team members (comma-separated): ");
        Set<String> animalTypes = new LinkedHashSet<>(
                input.readCommaList("Animal categories handled (Bird, Reptile, Mammal - comma-separated): "));
        Set<String> skills = new LinkedHashSet<>(
                input.readCommaList("Rescue skills (e.g., Bird Handling, Height Rescue - comma-separated): "));
        List<String> eqNames = input.readCommaList(
                "Available equipment (e.g., Climbing Equipment, Animal Carrier - comma-separated): ");
        int maxIncidents = input.readIntInRange("Maximum simultaneous incidents: ", -5, 50);

        List<Equipment> equipmentList = new ArrayList<>();
        for (String name : eqNames) {
            equipmentList.add(new Equipment(name));
        }

        try {
            RescueTeam team = new RescueTeam(teamId, members, animalTypes, skills, equipmentList, maxIncidents);
            manager.registerTeam(team);
            fileManager.saveTeams(TEAMS_CSV, manager.getAllTeams());
            System.out.println("Team '" + team.getTeamId() + "' registered successfully with status Available (workload 0).");
        } catch (InvalidTeamException | DuplicateIdException e) {
            System.out.println("[Team Registration Error] " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[File Write Error] Could not save teams CSV: " + e.getMessage());
        }
    }

    /** UC05: Search available suitable teams for an incident. */
    private void handleSearchAvailableTeams() {
        System.out.println("\n--- Search Suitable Rescue Teams ---");
        String incidentId = input.readNonEmpty("Enter Incident ID: ");
        RescueIncident incident = manager.getIncidentById(incidentId);
        if (incident == null) {
            System.out.println("No incident found with ID '" + incidentId + "'.");
            return;
        }
        List<RescueTeam> suitable = manager.searchSuitableTeams(incident.getIncidentId());
        if (suitable.isEmpty()) {
            System.out.println("No suitable available team found. Incident "
                    + incident.getIncidentId() + " remains in Pending Assignment.");
            return;
        }
        System.out.println("Suitable teams for " + incident.getIncidentId()
                + " (ranked by lowest workload first):");
        for (RescueTeam team : suitable) {
            System.out.println("  " + team);
        }
    }

    /** UC06: Assign a rescue team to a Pending Assignment incident. */
    private void handleAssignRescueTeam() {
        System.out.println("\n--- Assign Rescue Team ---");
        List<RescueIncident> pending = manager.getPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("There are currently no Pending Assignment incidents.");
            return;
        }
        System.out.println("Pending incidents (highest priority first):");
        for (RescueIncident inc : pending) {
            System.out.println("  " + inc);
        }

        String incidentId = input.readNonEmpty("\nEnter Incident ID to assign: ");
        RescueIncident incident = manager.getIncidentById(incidentId);
        if (incident == null) {
            System.out.println("No incident found with ID '" + incidentId + "'.");
            return;
        }
        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            System.out.println("Incident " + incident.getIncidentId()
                    + " is already " + incident.getStatus() + ".");
            return;
        }

        // UC06 includes UC05 (Search Available Teams)
        List<RescueTeam> suitable = manager.searchSuitableTeams(incident.getIncidentId());
        if (suitable.isEmpty()) {
            System.out.println("No suitable team is currently available. Incident stays Pending Assignment.");
        } else {
            System.out.println("\nRecommended suitable teams (least busy first):");
            for (RescueTeam t : suitable) {
                System.out.println("  " + t);
            }
        }

        System.out.println("\nAll registered teams:");
        for (RescueTeam t : manager.getAllTeams()) {
            System.out.println("  " + t);
        }

        String teamId = input.readLine("\nEnter Team ID to assign (or press Enter to cancel): ");
        if (teamId.isEmpty()) return;

        try {
            manager.assignTeam(incident.getIncidentId(), teamId, coordinator);
            saveAllData();
            System.out.println("Team '" + teamId.toUpperCase() + "' assigned to incident "
                    + incident.getIncidentId() + " successfully!");
        } catch (TeamUnavailableException | MissingEquipmentException | InvalidTeamException
                 | IllegalArgumentException | IllegalStateException e) {
            System.out.println("[Assignment Rejected] " + e.getMessage());
        }
    }

    /** UC07: Update the status of an incident (releases team when Completed). */
    private void handleUpdateIncidentStatus() {
        System.out.println("\n--- Update Incident Status ---");
        for (RescueIncident inc : manager.getIncidentsSortedByPriority()) {
            System.out.println("  " + inc);
        }
        String incidentId = input.readNonEmpty("\nEnter Incident ID to update: ");
        if (manager.getIncidentById(incidentId) == null) {
            System.out.println("No incident found with ID '" + incidentId + "'.");
            return;
        }

        String statusRaw = input.readNonEmpty("Enter new status (Pending Assignment / Assigned / In Progress / Completed): ");
        String note = input.readLine("Progress note (optional): ");

        try {
            IncidentStatus newStatus = IncidentStatus.fromString(statusRaw);
            manager.updateIncidentStatus(incidentId, newStatus,
                    note.isEmpty() ? "Status updated to " + newStatus : note, coordinator);
            saveAllData();
            System.out.println("Incident " + incidentId.toUpperCase() + " updated to '" + newStatus + "'.");
            if (newStatus == IncidentStatus.COMPLETED) {
                System.out.println("Assigned team workload reduced and availability refreshed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("[Status Update Rejected] " + e.getMessage());
        }
    }

    /** UC08: Generate a formatted text report of completed and pending incidents. */
    private void handleGenerateRescueReport() {
        System.out.println("\n--- Generate Rescue Report ---");
        try {
            fileManager.saveIncidents(INCIDENTS_CSV, manager.getAllIncidents());
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String reportPath = "reports/rescue_report_" + stamp + ".txt";
            String created = fileManager.generateRescueReport(INCIDENTS_CSV, reportPath);
            System.out.println("Rescue report created successfully at: " + created);
        } catch (IOException e) {
            System.out.println("[File Error] Could not generate rescue report: " + e.getMessage());
        }
    }

    /** Brief Section 7: Run all 3 multithreading demonstrations. */
    private void handleConcurrencyDemo() {
        System.out.println("\n=== Running Concurrency Demonstrations (Brief Section 7) ===");
        try {
            simulator.processIncomingReportsConcurrently(INCOMING_CSV, manager, fileManager);
            simulator.calculatePrioritiesConcurrently(manager);
            simulator.searchTeamsForPendingConcurrently(manager);
            saveAllData();
            System.out.println("\nConcurrency simulation complete. Updated incidents saved to " + INCIDENTS_CSV);
        } catch (IOException e) {
            System.out.println("[File Error] Could not load incoming reports file (" + INCOMING_CSV + "): " + e.getMessage());
        }
    }

    private void saveAllData() {
        try {
            fileManager.saveTeams(TEAMS_CSV, manager.getAllTeams());
            fileManager.saveIncidents(INCIDENTS_CSV, manager.getAllIncidents());
        } catch (IOException e) {
            System.out.println("[File Write Error] Could not save CSV files: " + e.getMessage());
        }
    }
}
