
package wildlife.concurrency;

import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;
import wildlife.service.IncidentManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Runnable task (Brief 7c): searches for suitable rescue teams for a pending incident concurrently.
 */
public class TeamSearchTask implements Runnable {
    private final RescueIncident incident;
    private final IncidentManager manager;
    private List<RescueTeam> matchedTeams = new ArrayList<>();

    public TeamSearchTask(RescueIncident incident, IncidentManager manager) {
        this.incident = incident;
        this.manager = manager;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        matchedTeams = manager.searchSuitableTeams(incident.getIncidentId());
        if (matchedTeams.isEmpty()) {
            System.out.printf("  [%s] %s (%s): No suitable team available -> stays Pending Assignment%n",
                    threadName, incident.getIncidentId(), incident.getPriorityLevel());
        } else {
            RescueTeam best = matchedTeams.get(0);
            System.out.printf("  [%s] %s (%s): Found %d team(s); best match = %s (workload %d/%d)%n",
                    threadName, incident.getIncidentId(), incident.getPriorityLevel(),
                    matchedTeams.size(), best.getTeamId(),
                    best.getCurrentWorkload(), best.getMaxSimultaneousIncidents());
        }
    }

    public List<RescueTeam> getMatchedTeams() {
        return new ArrayList<>(matchedTeams);
    }
}
