
package wildlife.app;

import wildlife.io.FileManager;
import wildlife.model.RescueCoordinator;
import wildlife.service.IncidentManager;

import java.io.IOException;

/**
 * Entry point for the Urban Wildlife Rescue Coordination System.
 */
public class Main {
    private static final String TEAMS_CSV = "data/teams.csv";
    private static final String INCIDENTS_CSV = "data/incidents.csv";

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();
        FileManager fileManager = new FileManager();
        RescueCoordinator coordinator = new RescueCoordinator("COORD-01", "Rumin De Zoysa");

        System.out.println("Starting Urban Wildlife Rescue Coordination System...");

        try {
            int teamsLoaded = fileManager.loadTeams(TEAMS_CSV, manager);
            System.out.println("Loaded " + teamsLoaded + " rescue team(s) from " + TEAMS_CSV);
        } catch (IOException e) {
            System.out.println("[Startup Warning] Could not read " + TEAMS_CSV + ": " + e.getMessage());
        }

        try {
            int incidentsLoaded = fileManager.loadIncidents(INCIDENTS_CSV, manager);
            System.out.println("Loaded " + incidentsLoaded + " incident(s) from " + INCIDENTS_CSV);
        } catch (IOException e) {
            System.out.println("[Startup Warning] Could not read " + INCIDENTS_CSV + ": " + e.getMessage());
        }

        ConsoleMenu menu = new ConsoleMenu(manager, fileManager, coordinator);
        menu.start();
    }
}
