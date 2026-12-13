
package wildlife.concurrency;

import wildlife.io.FileManager;
import wildlife.model.RescueIncident;
import wildlife.service.IncidentManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class ConcurrencySimulator {

    /** 7a: Processes multiple incoming rescue reports from CSV concurrently. */
    public List<RescueIncident> processIncomingReportsConcurrently(
            String incomingCsvPath, IncidentManager manager, FileManager fileManager) throws IOException {

        List<String[]> rows = fileManager.loadIncomingReportRows(incomingCsvPath);
        List<IncidentIntakeTask> tasks = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        System.out.println("\n--- [Concurrency 7a] Processing " + rows.size() + " incoming reports in parallel ---");
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            int count = Integer.parseInt(r[4].trim());
            boolean danger = r[5].trim().equalsIgnoreCase("Yes");
            List<String> reqs = r[6].trim().equalsIgnoreCase("None") || r[6].trim().isEmpty()
                    ? new ArrayList<>()
                    : Arrays.asList(r[6].split(";"));

            IncidentIntakeTask task = new IncidentIntakeTask(
                    manager, r[0].trim(), r[1].trim(), r[2].trim(), r[3].trim(),
                    count, danger, reqs, r[7].trim()
            );
            tasks.add(task);
            threads.add(new Thread(task, "Intake-" + (i + 1)));
        }

        // Loop 1: start all threads asynchronously
        for (Thread t : threads) {
            t.start();
        }
        // Loop 2: wait for all threads to complete
        joinAll(threads);

        List<RescueIncident> created = new ArrayList<>();
        for (IncidentIntakeTask task : tasks) {
            if (task.getCreatedIncident() != null) {
                created.add(task.getCreatedIncident());
            }
        }
        return created;
    }

    /** 7b: Recalculates priority scores for all incidents concurrently. */
    public void calculatePrioritiesConcurrently(IncidentManager manager) {
        List<RescueIncident> allIncidents = manager.getAllIncidents();
        List<Thread> threads = new ArrayList<>();

        System.out.println("\n--- [Concurrency 7b] Calculating priorities for " + allIncidents.size() + " incidents in parallel ---");
        for (int i = 0; i < allIncidents.size(); i++) {
            PriorityCalculationTask task = new PriorityCalculationTask(
                    allIncidents.get(i), manager.getPriorityCalculator());
            threads.add(new Thread(task, "Priority-" + (i + 1)));
        }

        for (Thread t : threads) {
            t.start();
        }
        joinAll(threads);
    }

    /** 7c: Searches suitable rescue teams for all pending incidents concurrently. */
    public void searchTeamsForPendingConcurrently(IncidentManager manager) {
        List<RescueIncident> pending = manager.getPendingIncidents();
        List<Thread> threads = new ArrayList<>();

        System.out.println("\n--- [Concurrency 7c] Searching suitable teams for " + pending.size() + " pending incidents in parallel ---");
        for (int i = 0; i < pending.size(); i++) {
            TeamSearchTask task = new TeamSearchTask(pending.get(i), manager);
            threads.add(new Thread(task, "Matcher-" + (i + 1)));
        }

        for (Thread t : threads) {
            t.start();
        }
        joinAll(threads);
    }

    private void joinAll(List<Thread> threads) {
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}