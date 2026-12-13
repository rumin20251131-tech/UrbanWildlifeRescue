
package wildlife.io;

import wildlife.exception.DuplicateIdException;
import wildlife.exception.InvalidAnimalTypeException;
import wildlife.exception.InvalidCsvDataException;
import wildlife.exception.InvalidPriorityDataException;
import wildlife.exception.InvalidTeamException;
import wildlife.exception.MissingLocationException;
import wildlife.model.Animal;
import wildlife.model.AnimalCondition;
import wildlife.model.AnimalFactory;
import wildlife.model.Equipment;
import wildlife.model.IncidentStatus;
import wildlife.model.PriorityLevel;
import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;
import wildlife.model.TeamStatus;
import wildlife.service.IncidentManager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FileManager {
    private static final String TEAMS_HEADER =
            "teamId,members,animalTypes,skills,equipment,status,maxIncidents,workload";
    private static final String INCIDENTS_HEADER =
            "id,animalType,species,condition,location,count,danger,requirements,contact,score,level,status,teamId";

    /** Loads rescue teams from CSV. Bad lines are logged and skipped. */
    public int loadTeams(String filePath, IncidentManager manager) throws IOException {
        int loadedCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip header
            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;
                try {
                    RescueTeam team = parseTeamLine(line, lineNum);
                    manager.registerTeam(team);
                    loadedCount++;
                } catch (InvalidCsvDataException | InvalidTeamException | DuplicateIdException e) {
                    System.out.println("[CSV Warning - Teams line " + lineNum + "] Skipping bad row: " + e.getMessage());
                }
            }
        }
        return loadedCount;
    }

    private RescueTeam parseTeamLine(String line, int lineNum)
            throws InvalidCsvDataException, InvalidTeamException {
        String[] parts = line.split(",", -1);
        if (parts.length < 8) {
            throw new InvalidCsvDataException("Expected 8 columns on line " + lineNum + ", found " + parts.length);
        }
        try {
            String teamId = parts[0].trim();
            List<String> members = splitSemicolonList(parts[1]);
            Set<String> animalTypes = new LinkedHashSet<>(splitSemicolonList(parts[2]));
            Set<String> skills = new LinkedHashSet<>(splitSemicolonList(parts[3]));

            List<Equipment> equipmentList = new ArrayList<>();
            for (String eqName : splitSemicolonList(parts[4])) {
                equipmentList.add(new Equipment(eqName));
            }

            TeamStatus status = TeamStatus.fromString(parts[5].trim());
            int maxIncidents = Integer.parseInt(parts[6].trim());
            int workload = Integer.parseInt(parts[7].trim());

            return new RescueTeam(teamId, members, animalTypes, skills, equipmentList,
                    status, maxIncidents, workload);
        } catch (IllegalArgumentException e) {
            throw new InvalidCsvDataException("Malformed value on line " + lineNum + ": " + e.getMessage());
        }
    }

    /** Loads incidents from CSV. Bad lines are logged and skipped; valid rows still load. */
    public int loadIncidents(String filePath, IncidentManager manager) throws IOException {
        int loadedCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip header
            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;
                try {
                    RescueIncident incident = parseIncidentLine(line, lineNum, manager);
                    manager.addLoadedIncident(incident);
                    loadedCount++;
                } catch (InvalidCsvDataException | InvalidAnimalTypeException
                         | MissingLocationException | InvalidPriorityDataException
                         | DuplicateIdException e) {
                    System.out.println("[CSV Warning - Incidents line " + lineNum + "] Skipping bad row: " + e.getMessage());
                }
            }
        }
        return loadedCount;
    }

    private RescueIncident parseIncidentLine(String line, int lineNum, IncidentManager manager)
            throws InvalidCsvDataException, InvalidAnimalTypeException,
            MissingLocationException, InvalidPriorityDataException {
        String[] parts = line.split(",", -1);
        if (parts.length < 13) {
            throw new InvalidCsvDataException("Expected 13 columns on line " + lineNum + ", found " + parts.length);
        }
        try {
            String id = parts[0].trim();
            if (id.isEmpty()) {
                throw new InvalidCsvDataException("Missing incident ID on line " + lineNum);
            }
            Animal animal = AnimalFactory.createAnimal(parts[1].trim(), parts[2].trim());
            AnimalCondition condition = AnimalCondition.fromString(parts[3].trim());
            String location = parts[4].trim();
            int count = Integer.parseInt(parts[5].trim());
            boolean danger = parts[6].trim().equalsIgnoreCase("Yes")
                    || parts[6].trim().equalsIgnoreCase("true");
            List<String> requirements = splitSemicolonList(parts[7]);
            String contact = parts[8].trim();
            int score = Integer.parseInt(parts[9].trim());
            PriorityLevel level = PriorityLevel.valueOf(parts[10].trim().toUpperCase());
            IncidentStatus status = IncidentStatus.fromString(parts[11].trim());
            String teamId = parts[12].trim();

            RescueIncident incident = new RescueIncident(
                    id, animal, condition, location, count, danger,
                    requirements, contact, score, level, status
            );

            if (manager != null && !teamId.isEmpty() && !teamId.equalsIgnoreCase("NONE")) {
                RescueTeam team = manager.getTeamById(teamId);
                if (team != null) {
                    incident.setAssignedTeam(team);
                }
            }
            return incident;
        } catch (IllegalArgumentException e) {
            throw new InvalidCsvDataException("Malformed value on line " + lineNum + ": " + e.getMessage());
        }
    }

    /** Saves all rescue teams to CSV using try-with-resources. */
    public void saveTeams(String filePath, List<RescueTeam> teams) throws IOException {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(TEAMS_HEADER);
            writer.newLine();
            for (RescueTeam team : teams) {
                writer.write(team.toCsvRow());
                writer.newLine();
            }
        }
    }

    /** Saves all incidents to CSV using try-with-resources. */
    public void saveIncidents(String filePath, List<RescueIncident> incidents) throws IOException {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(INCIDENTS_HEADER);
            writer.newLine();
            for (RescueIncident incident : incidents) {
                writer.write(incident.toCsvRow());
                writer.newLine();
            }
        }
    }

    /** Reads raw incoming report rows (used by ConcurrencySimulator). */
    public List<String[]> loadIncomingReportRows(String filePath) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 8) {
                    rows.add(parts);
                }
            }
        }
        return rows;
    }


    public String generateRescueReport(String incidentsCsvPath, String reportFilePath) throws IOException {
        File parentDir = new File(incidentsCsvPath).getParentFile();
        File siblingTeams = (parentDir == null) ? new File("teams.csv") : new File(parentDir, "teams.csv");
        String teamsCsvPath = siblingTeams.exists() ? siblingTeams.getPath() : null;
        return generateRescueReport(incidentsCsvPath, teamsCsvPath, reportFilePath);
    }

    public String generateRescueReport(String incidentsCsvPath, String teamsCsvPath, String reportFilePath) throws IOException {
        IncidentManager snapshotManager = new IncidentManager();
        if (teamsCsvPath != null && new File(teamsCsvPath).exists()) {
            loadTeams(teamsCsvPath, snapshotManager);
        }
        loadIncidents(incidentsCsvPath, snapshotManager);
        List<RescueIncident> allIncidents = snapshotManager.getIncidentsSortedByPriority();

        ensureParentDirectory(reportFilePath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportFilePath))) {
            String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            writer.write("======================================================================");
            writer.newLine();
            writer.write("       URBAN WILDLIFE RESCUE COORDINATION SYSTEM - RESCUE REPORT");
            writer.newLine();
            writer.write("  Student: Rumin De Zoysa (RGU ID: 2609812) | Generated: " + generatedAt);
            writer.newLine();
            writer.write("======================================================================");
            writer.newLine();
            writer.newLine();

            if (allIncidents.isEmpty()) {
                writer.write("No incidents recorded in " + incidentsCsvPath + ".");
                writer.newLine();
                return reportFilePath;
            }

            // UC08 Fork/Join: collect Completed and Pending/Active incidents concurrently
            List<RescueIncident> completed = new ArrayList<>();
            List<RescueIncident> pending = new ArrayList<>();

            Thread completedCollector = new Thread(() -> {
                for (RescueIncident inc : allIncidents) {
                    if (inc.getStatus() == IncidentStatus.COMPLETED) {
                        completed.add(inc);
                    }
                }
            }, "Collect-Completed");

            Thread pendingCollector = new Thread(() -> {
                for (RescueIncident inc : allIncidents) {
                    if (inc.getStatus() != IncidentStatus.COMPLETED) {
                        pending.add(inc);
                    }
                }
            }, "Collect-Pending");

            completedCollector.start();
            pendingCollector.start();
            try {
                completedCollector.join();
                pendingCollector.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            Collections.sort(completed);
            Collections.sort(pending);

            int critical = 0, high = 0, medium = 0, low = 0;
            int pendingAssign = 0, assigned = 0, inProgress = 0;
            for (RescueIncident inc : allIncidents) {
                switch (inc.getPriorityLevel()) {
                    case CRITICAL: critical++; break;
                    case HIGH: high++; break;
                    case MEDIUM: medium++; break;
                    case LOW: low++; break;
                }
                switch (inc.getStatus()) {
                    case PENDING_ASSIGNMENT: pendingAssign++; break;
                    case ASSIGNED: assigned++; break;
                    case IN_PROGRESS: inProgress++; break;
                    case COMPLETED: break;
                }
            }

            writer.write("SUMMARY");
            writer.newLine();
            writer.write("  Total Incidents : " + allIncidents.size());
            writer.newLine();
            writer.write(String.format("  By Priority     : Critical=%d | High=%d | Medium=%d | Low=%d",
                    critical, high, medium, low));
            writer.newLine();
            writer.write(String.format("  By Status       : Pending Assignment=%d | Assigned=%d | In Progress=%d | Completed=%d",
                    pendingAssign, assigned, inProgress, completed.size()));
            writer.newLine();
            writer.newLine();

            writer.write("PENDING / ACTIVE INCIDENTS (" + pending.size() + ")");
            writer.newLine();
            writer.write("----------------------------------------------------------------------");
            writer.newLine();
            if (pending.isEmpty()) {
                writer.write("  None.");
                writer.newLine();
            } else {
                for (RescueIncident inc : pending) {
                    writer.write("  " + inc.toString());
                    writer.newLine();
                }
            }
            writer.newLine();

            writer.write("COMPLETED INCIDENTS (" + completed.size() + ")");
            writer.newLine();
            writer.write("----------------------------------------------------------------------");
            writer.newLine();
            if (completed.isEmpty()) {
                writer.write("  None.");
                writer.newLine();
            } else {
                for (RescueIncident inc : completed) {
                    writer.write("  " + inc.toString());
                    writer.newLine();
                }
            }
        }
        return reportFilePath;
    }

    private List<String> splitSemicolonList(String field) {
        List<String> items = new ArrayList<>();
        if (field == null || field.trim().isEmpty() || field.trim().equalsIgnoreCase("None")) {
            return items;
        }
        for (String item : Arrays.asList(field.split(";"))) {
            if (!item.trim().isEmpty()) {
                items.add(item.trim());
            }
        }
        return items;
    }

    private void ensureParentDirectory(String filePath) {
        File parent = new File(filePath).getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
