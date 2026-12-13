
package wildlife;

import org.junit.jupiter.api.Test;
import wildlife.exception.TeamUnavailableException;
import wildlife.io.FileManager;
import wildlife.model.AnimalCondition;
import wildlife.model.RescueCoordinator;
import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;
import wildlife.service.IncidentManager;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * File integrity (Brief 5, 6f, 6g) and concurrency stress tests (Brief 7).
 */
public class FileAndConcurrencyTest {

    @Test
    void testCsvBadRowSkippingMissingFileAndReports() throws Exception {
        FileManager fm = new FileManager();
        File tmpDir = Files.createTempDirectory("wildlife_junit_").toFile();
        File badCsv = new File(tmpDir, "bad_incidents.csv");
        File emptyCsv = new File(tmpDir, "empty_incidents.csv");
        File reportFile = new File(tmpDir, "report.txt");
        File emptyReportFile = new File(tmpDir, "empty_report.txt");

        // 6g: Missing file throws IOException
        assertThrows(IOException.class, () -> fm.loadTeams("data/no_such_file.csv", new IncidentManager()));

        // 6f: 1 valid row + 1 malformed row -> skips bad row, loads valid row
        try (BufferedWriter w = new BufferedWriter(new FileWriter(badCsv))) {
            w.write("id,animalType,species,condition,location,count,danger,requirements,contact,score,level,status,teamId\n");
            w.write("INC501,Bird,Crow,INJURED,Highway,1,Yes,Animal Carrier,077,85,CRITICAL,PENDING_ASSIGNMENT,NONE\n");
            w.write("INC502,Unicorn,Bad,INJURED,Park,not_a_num,No,None,077,10,LOW,PENDING_ASSIGNMENT,NONE\n");
        }
        IncidentManager mgr = new IncidentManager();
        assertEquals(1, fm.loadIncidents(badCsv.getAbsolutePath(), mgr));

        fm.generateRescueReport(badCsv.getAbsolutePath(), reportFile.getAbsolutePath());
        String reportText = Files.readString(reportFile.toPath());
        assertTrue(reportText.contains("Total Incidents : 1"));
        assertTrue(reportText.contains("INC501"));

        // UC08 empty report alternative flow
        try (BufferedWriter w = new BufferedWriter(new FileWriter(emptyCsv))) {
            w.write("id,animalType,species,condition,location,count,danger,requirements,contact,score,level,status,teamId\n");
        }
        fm.generateRescueReport(emptyCsv.getAbsolutePath(), emptyReportFile.getAbsolutePath());
        assertTrue(Files.readString(emptyReportFile.toPath()).contains("No incidents recorded"));
    }

    @Test
    void testConcurrentIntakeAndRaceConditionProtection() throws Exception {
        IncidentManager manager = new IncidentManager();
        RescueCoordinator coord = new RescueCoordinator("COORD-01", "Rumin De Zoysa");

        List<Thread> intakeThreads = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            final int idx = i;
            intakeThreads.add(new Thread(() -> {
                try {
                    manager.reportIncident("Bird", "Bird-" + idx, AnimalCondition.INJURED,
                            "Main Highway", 1, true, Collections.emptyList(), "077-" + idx);
                } catch (Exception ignored) { }
            }));
        }
        for (Thread t : intakeThreads) t.start();
        for (Thread t : intakeThreads) t.join();

        List<RescueIncident> all = manager.getAllIncidents();
        Set<String> uniqueIds = new HashSet<>();
        for (RescueIncident inc : all) uniqueIds.add(inc.getIncidentId());
        assertEquals(20, all.size());
        assertEquals(20, uniqueIds.size());

        // 10 threads racing for 1 team with maxSimultaneousIncidents = 2
        RescueTeam limitedTeam = new RescueTeam("T_RACE", Arrays.asList("Alex"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Collections.emptyList(), 2);
        manager.registerTeam(limitedTeam);

        AtomicInteger assigned = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        List<Thread> raceThreads = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            final String incId = all.get(i).getIncidentId();
            raceThreads.add(new Thread(() -> {
                try {
                    manager.assignTeam(incId, "T_RACE", coord);
                    assigned.incrementAndGet();
                } catch (TeamUnavailableException e) {
                    rejected.incrementAndGet();
                } catch (Exception ignored) { }
            }));
        }
        for (Thread t : raceThreads) t.start();
        for (Thread t : raceThreads) t.join();

        assertEquals(2, assigned.get());
        assertEquals(8, rejected.get());
        assertEquals(2, limitedTeam.getCurrentWorkload());
    }
}