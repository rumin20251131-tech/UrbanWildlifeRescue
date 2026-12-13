
package wildlife.service;

import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class TeamMatcher {

    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> allTeams) {
        List<RescueTeam> matches = new ArrayList<>();
        if (incident == null || allTeams == null) {
            return matches;
        }

        String requiredAnimalType = incident.getAnimal().getAnimalType();
        String requiredSkill = incident.getAnimal().getRequiredSkill(); // Polymorphic call
        List<String> requiredEquipment = incident.getSpecialRequirements();

        for (RescueTeam team : allTeams) {
            if (team == null) continue;
            if (!team.canHandleAnimal(requiredAnimalType)) continue;
            if (!team.hasSkill(requiredSkill)) continue;
            if (!team.hasRequiredEquipment(requiredEquipment)) continue;
            if (!team.isAvailable()) continue;
            matches.add(team);
        }

        // Rank by lowest current workload first, then by team ID
        matches.sort(Comparator.comparingInt(RescueTeam::getCurrentWorkload)
                .thenComparing(RescueTeam::getTeamId));

        return matches;
    }
}
