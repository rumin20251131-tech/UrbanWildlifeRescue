
package wildlife.service;

import wildlife.exception.DuplicateIdException;
import wildlife.exception.InvalidAnimalTypeException;
import wildlife.exception.InvalidPriorityDataException;
import wildlife.exception.InvalidTeamException;
import wildlife.exception.MissingEquipmentException;
import wildlife.exception.MissingLocationException;
import wildlife.exception.TeamUnavailableException;
import wildlife.model.Animal;
import wildlife.model.AnimalCondition;
import wildlife.model.AnimalFactory;
import wildlife.model.IncidentStatus;
import wildlife.model.PriorityLevel;
import wildlife.model.RescueCoordinator;
import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class IncidentManager {
    private final Map<String, RescueIncident> incidents = new LinkedHashMap<>();
    private final Map<String, RescueTeam> teams = new LinkedHashMap<>();

    private final Object incidentsLock = new Object();
    private final Object teamsLock = new Object();

    private final PriorityCalculator priorityCalculator;
    private final TeamMatcher teamMatcher;

    public IncidentManager(PriorityCalculator priorityCalculator, TeamMatcher teamMatcher) {
        this.priorityCalculator = priorityCalculator;
        this.teamMatcher = teamMatcher;
    }

    public IncidentManager() {
        this(new PriorityCalculator(), new TeamMatcher());
    }

    /**
     * UC01 + UC02: Creates a new incident, assesses priority concurrently (no lock held),
     * and stores it safely in the shared map.
     */
    public RescueIncident reportIncident(String animalType,
                                         String species,
                                         AnimalCondition condition,
                                         String location,
                                         int animalCount,
                                         boolean immediateDanger,
                                         List<String> specialRequirements,
                                         String reporterContact)
            throws InvalidAnimalTypeException, MissingLocationException,
            InvalidPriorityDataException, DuplicateIdException {


        Animal animal = AnimalFactory.createAnimal(animalType, species);

        RescueIncident incident = new RescueIncident(
                animal, condition, location, animalCount,
                immediateDanger, specialRequirements, reporterContact
        );


        int score = priorityCalculator.calculateScore(incident);

        PriorityLevel level = priorityCalculator.classify(score);
        incident.setPriority(score, level);

        addIncidentInternal(incident);
        return incident;
    }

    /** Adds an incident loaded from CSV, rejecting duplicate IDs (Brief 6e). */
    public void addLoadedIncident(RescueIncident incident) throws DuplicateIdException {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }
        addIncidentInternal(incident);
    }

    private void addIncidentInternal(RescueIncident incident) throws DuplicateIdException {
        synchronized (incidentsLock) {
            if (incidents.containsKey(incident.getIncidentId())) {
                throw new DuplicateIdException("Incident", incident.getIncidentId());
            }
            incidents.put(incident.getIncidentId(), incident);
        }
    }


    /** UC04: Registers a new rescue team, rejecting duplicate IDs (Brief 6d & 6e). */
    public void registerTeam(RescueTeam team) throws InvalidTeamException, DuplicateIdException {
        if (team == null) {
            throw new InvalidTeamException("Team cannot be null.");
        }
        String normalizedId = team.getTeamId().trim().toUpperCase();
        synchronized (teamsLock) {
            if (teams.containsKey(normalizedId)) {
                throw new DuplicateIdException("Team", team.getTeamId());
            }
            teams.put(normalizedId, team);
        }
    }

    /** UC03: Returns all incidents ordered by priority (Critical / highest score first). */
    public List<RescueIncident> getIncidentsSortedByPriority() {
        List<RescueIncident> copy;
        synchronized (incidentsLock) {
            copy = new ArrayList<>(incidents.values());
        }
        Collections.sort(copy);
        return copy;
    }

    public List<RescueIncident> getAllIncidents() {
        synchronized (incidentsLock) {
            return new ArrayList<>(incidents.values());
        }
    }

    public List<RescueIncident> getPendingIncidents() {
        List<RescueIncident> pending = new ArrayList<>();
        for (RescueIncident inc : getIncidentsSortedByPriority()) {
            if (inc.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(inc);
            }
        }
        return pending;
    }

    public RescueIncident getIncidentById(String incidentId) {
        if (incidentId == null) return null;
        synchronized (incidentsLock) {
            return incidents.get(incidentId.trim().toUpperCase());
        }
    }

    public List<RescueTeam> getAllTeams() {
        synchronized (teamsLock) {
            return new ArrayList<>(teams.values());
        }
    }

    public RescueTeam getTeamById(String teamId) {
        if (teamId == null) return null;
        synchronized (teamsLock) {
            return teams.get(teamId.trim().toUpperCase());
        }
    }

    /** UC05: Finds suitable available teams for an incident, ranked least busy first. */
    public List<RescueTeam> searchSuitableTeams(String incidentId) {
        RescueIncident incident = getIncidentById(incidentId);
        if (incident == null) {
            return new ArrayList<>();
        }
        return teamMatcher.findSuitableTeams(incident, getAllTeams());
    }

    /**
     * UC06: Assigns a chosen team to a Pending Assignment incident.
     * Re-validates required equipment (Brief 6i) and thread-safe availability (Brief 6h).
     */
    public void assignTeam(String incidentId, String teamId, RescueCoordinator coordinator)
            throws TeamUnavailableException, MissingEquipmentException, InvalidTeamException {

        RescueIncident incident = getIncidentById(incidentId);
        if (incident == null) {
            throw new IllegalArgumentException("No incident found with ID: " + incidentId);
        }
        RescueTeam team = getTeamById(teamId);
        if (team == null) {
            throw new InvalidTeamException("No rescue team found with ID: " + teamId);
        }
        // Verify team is qualified for this animal category and required skill
        if (!team.canHandleAnimal(incident.getAnimal().getAnimalType())
                || !team.hasSkill(incident.getAnimal().getRequiredSkill())) {
            throw new InvalidTeamException("Team " + team.getTeamId()
                    + " is not qualified for " + incident.getAnimal().getAnimalType()
                    + " (" + incident.getAnimal().getRequiredSkill() + ").");
        }

        // Check required equipment first (Brief 6i)
        List<String> missingEq = team.findMissingEquipment(incident.getSpecialRequirements());
        if (!missingEq.isEmpty()) {
            throw new MissingEquipmentException(team.getTeamId(), String.join(", ", missingEq));
        }

        // Synchronise on incident then atomically claim team slot (prevents double-assignment)
        synchronized (incident) {
            if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
                throw new IllegalStateException("Incident " + incident.getIncidentId()
                        + " is already " + incident.getStatus() + ".");
            }
            // Thread-safe workload increment (throws TeamUnavailableException if full/unavailable)
            team.assignIncident();
            incident.setAssignedTeam(team);
            incident.updateStatus(IncidentStatus.ASSIGNED,
                    "Assigned to team " + team.getTeamId(), coordinator);
        }
    }

    /**
     * UC07: Updates incident status. When marked COMPLETED, releases the assigned team
     * by decreasing its workload and making it Available again if below max capacity.
     */
    public void updateIncidentStatus(String incidentId,
                                     IncidentStatus newStatus,
                                     String note,
                                     RescueCoordinator coordinator) {
        RescueIncident incident = getIncidentById(incidentId);
        if (incident == null) {
            throw new IllegalArgumentException("No incident found with ID: " + incidentId);
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        synchronized (incident) {
            IncidentStatus previous = incident.getStatus();
            if (previous == IncidentStatus.COMPLETED && newStatus != IncidentStatus.COMPLETED) {
                throw new IllegalArgumentException("Incident " + incident.getIncidentId()
                        + " is already Completed and cannot be reopened.");
            }
            incident.updateStatus(newStatus, note, coordinator);

            if (newStatus == IncidentStatus.COMPLETED
                    && previous != IncidentStatus.COMPLETED
                    && incident.getAssignedTeam() != null) {
                incident.getAssignedTeam().releaseIncident();
            }
        }
    }

    public PriorityCalculator getPriorityCalculator() {
        return priorityCalculator;
    }

    public TeamMatcher getTeamMatcher() {
        return teamMatcher;
    }
}