
package wildlife.model;

import wildlife.exception.InvalidTeamException;
import wildlife.exception.TeamUnavailableException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a wildlife rescue team profile (Brief Section 2).
 * Demonstrates Aggregation (RescueTeam o-- Equipment), Realization (CsvRecord),
 * Encapsulation (defensive copies), and Thread Safety (synchronized workload methods).
 */
public class RescueTeam implements CsvRecord {
    private String teamId;
    private List<String> members;
    private Set<String> supportedAnimalTypes;
    private Set<String> rescueSkills;
    private List<Equipment> equipmentList;
    private TeamStatus status;
    private int maxSimultaneousIncidents;
    private int currentWorkload;

    public RescueTeam(String teamId,
                      List<String> members,
                      Set<String> supportedAnimalTypes,
                      Set<String> rescueSkills,
                      List<Equipment> equipmentList,
                      TeamStatus status,
                      int maxSimultaneousIncidents,
                      int currentWorkload) throws InvalidTeamException {
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new InvalidTeamException("Team ID cannot be empty.");
        }
        if (members == null || members.isEmpty()) {
            throw new InvalidTeamException("Team '" + teamId + "' must have at least one member.");
        }
        if (supportedAnimalTypes == null || supportedAnimalTypes.isEmpty()) {
            throw new InvalidTeamException("Team '" + teamId + "' must handle at least one animal category.");
        }
        if (maxSimultaneousIncidents < 1) {
            throw new InvalidTeamException("Maximum simultaneous incidents must be at least 1.");
        }
        if (currentWorkload < 0 || currentWorkload > maxSimultaneousIncidents) {
            throw new InvalidTeamException("Current workload must be between 0 and " + maxSimultaneousIncidents + ".");
        }

        this.teamId = teamId.trim();
        this.members = new ArrayList<>(members);
        this.supportedAnimalTypes = new LinkedHashSet<>(supportedAnimalTypes);
        this.rescueSkills = (rescueSkills == null) ? new LinkedHashSet<>() : new LinkedHashSet<>(rescueSkills);
        this.equipmentList = new ArrayList<>();
        if (equipmentList != null) {
            for (Equipment eq : equipmentList) {
                addEquipment(eq);
            }
        }
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.currentWorkload = currentWorkload;
        this.status = (status == null) ? TeamStatus.AVAILABLE : status;
        if (this.status != TeamStatus.UNAVAILABLE && this.currentWorkload >= this.maxSimultaneousIncidents) {
            this.status = TeamStatus.ASSIGNED;
        }
    }

    /** Convenience constructor for registering a brand-new team (UC04: Available, workload 0). */
    public RescueTeam(String teamId,
                      List<String> members,
                      Set<String> supportedAnimalTypes,
                      Set<String> rescueSkills,
                      List<Equipment> equipmentList,
                      int maxSimultaneousIncidents) throws InvalidTeamException {
        this(teamId, members, supportedAnimalTypes, rescueSkills, equipmentList,
                TeamStatus.AVAILABLE, maxSimultaneousIncidents, 0);
    }

    /** Aggregation: Equipment is created outside and added to the team. */
    public void addEquipment(Equipment equipment) {
        if (equipment != null && !equipmentList.contains(equipment)) {
            equipmentList.add(equipment);
        }
    }

    public boolean canHandleAnimal(String animalType) {
        if (animalType == null) return false;
        for (String type : supportedAnimalTypes) {
            if (type.equalsIgnoreCase(animalType.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean hasSkill(String requiredSkill) {
        if (requiredSkill == null || requiredSkill.trim().isEmpty()) return true;
        for (String skill : rescueSkills) {
            if (skill.equalsIgnoreCase(requiredSkill.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean hasRequiredEquipment(List<String> requiredItems) {
        return findMissingEquipment(requiredItems).isEmpty();
    }

    /** Returns a list of any required equipment names that this team lacks. */
    public List<String> findMissingEquipment(List<String> requiredItems) {
        List<String> missing = new ArrayList<>();
        if (requiredItems == null) return missing;

        for (String req : requiredItems) {
            if (req == null || req.trim().isEmpty() || req.trim().equalsIgnoreCase("None")) {
                continue;
            }
            boolean found = false;
            for (Equipment eq : equipmentList) {
                if (eq.getName().equalsIgnoreCase(req.trim())) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                missing.add(req.trim());
            }
        }
        return missing;
    }

    /** Thread-safe availability check. */
    public synchronized boolean isAvailable() {
        return status != TeamStatus.UNAVAILABLE && currentWorkload < maxSimultaneousIncidents;
    }

    /**
     * Thread-safe assignment: prevents race conditions where two threads assign
     * past maxSimultaneousIncidents (Brief 6h & Concurrency pattern from QuickMart).
     */
    public synchronized void assignIncident() throws TeamUnavailableException {
        if (status == TeamStatus.UNAVAILABLE) {
            throw new TeamUnavailableException(teamId, "Team is marked Unavailable.");
        }
        if (currentWorkload >= maxSimultaneousIncidents) {
            throw new TeamUnavailableException(teamId,
                    "Team is already at maximum workload (" + currentWorkload + "/" + maxSimultaneousIncidents + ").");
        }
        currentWorkload++;
        if (currentWorkload >= maxSimultaneousIncidents) {
            status = TeamStatus.ASSIGNED;
        }
    }

    /**
     * Thread-safe release when an incident is Completed (UC07):
     * reduces workload and sets status back to Available only if below max and not Unavailable.
     */
    public synchronized void releaseIncident() {
        if (currentWorkload > 0) {
            currentWorkload--;
        }
        if (status != TeamStatus.UNAVAILABLE && currentWorkload < maxSimultaneousIncidents) {
            status = TeamStatus.AVAILABLE;
        }
    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return new ArrayList<>(members);
    }

    public Set<String> getSupportedAnimalTypes() {
        return new LinkedHashSet<>(supportedAnimalTypes);
    }

    public Set<String> getRescueSkills() {
        return new LinkedHashSet<>(rescueSkills);
    }

    public List<Equipment> getEquipmentList() {
        return new ArrayList<>(equipmentList);
    }

    public synchronized TeamStatus getStatus() {
        return status;
    }

    public synchronized void setStatus(TeamStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public synchronized int getCurrentWorkload() {
        return currentWorkload;
    }

    @Override
    public synchronized String toCsvRow() {
        List<String> eqNames = new ArrayList<>();
        for (Equipment eq : equipmentList) {
            eqNames.add(eq.getName());
        }
        return String.join(",",
                teamId,
                String.join(";", members),
                String.join(";", supportedAnimalTypes),
                String.join(";", rescueSkills),
                String.join(";", eqNames),
                status.name(),
                String.valueOf(maxSimultaneousIncidents),
                String.valueOf(currentWorkload)
        );
    }

    @Override
    public synchronized String toString() {
        return String.format("%s | Status: %-11s | Workload: %d/%d | Animals: %s | Skills: %s | Equipment: %s",
                teamId, status, currentWorkload, maxSimultaneousIncidents,
                String.join(", ", supportedAnimalTypes),
                String.join(", ", rescueSkills),
                equipmentList);
    }
}