
package wildlife;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wildlife.exception.DuplicateIdException;
import wildlife.exception.InvalidAnimalTypeException;
import wildlife.exception.InvalidTeamException;
import wildlife.exception.MissingEquipmentException;
import wildlife.exception.MissingLocationException;
import wildlife.exception.TeamUnavailableException;
import wildlife.model.Animal;
import wildlife.model.AnimalCondition;
import wildlife.model.AnimalFactory;
import wildlife.model.Equipment;
import wildlife.model.IncidentStatus;
import wildlife.model.PriorityLevel;
import wildlife.model.RescueCoordinator;
import wildlife.model.RescueIncident;
import wildlife.model.RescueTeam;
import wildlife.model.TeamStatus;
import wildlife.service.IncidentManager;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for Animal polymorphism, TeamMatcher ranking, IncidentManager workflow,
 * and custom exceptions (Brief Sections 2, 4, 6a-6e, 6h-6i).
 */
public class TeamMatcherAndManagerTest {
    private IncidentManager manager;
    private RescueCoordinator coordinator;

    @BeforeEach
    void setUp() {
        manager = new IncidentManager();
        coordinator = new RescueCoordinator("COORD-01", "Rumin De Zoysa");
    }

    @Test
    void testAnimalFactoryAndPolymorphism() throws Exception {
        Animal bird = AnimalFactory.createAnimal("Bird", "Eagle");
        Animal reptile = AnimalFactory.createAnimal("Reptile", "Python");
        Animal mammal = AnimalFactory.createAnimal("Mammal", "Civet");

        assertEquals("Bird Handling", bird.getRequiredSkill());
        assertEquals("Reptile Handling", reptile.getRequiredSkill());
        assertEquals("Mammal Handling", mammal.getRequiredSkill());
        assertThrows(InvalidAnimalTypeException.class, () -> AnimalFactory.createAnimal("Dragon", "Smaug"));
    }

    @Test
    void testTeamMatchingWorkloadRankingAndRelease() throws Exception {
        RescueTeam busy = new RescueTeam("T10", Arrays.asList("Amal"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Arrays.asList(new Equipment("Animal Carrier")), TeamStatus.AVAILABLE, 2, 1);
        RescueTeam free = new RescueTeam("T11", Arrays.asList("Nisha"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Arrays.asList(new Equipment("Animal Carrier")), TeamStatus.AVAILABLE, 2, 0);

        manager.registerTeam(busy);
        manager.registerTeam(free);

        RescueIncident inc = manager.reportIncident("Bird", "Owl", AnimalCondition.INJURED,
                "Main Highway", 1, true, Arrays.asList("Animal Carrier"), "077-111");

        List<RescueTeam> ranked = manager.searchSuitableTeams(inc.getIncidentId());
        assertEquals(2, ranked.size());
        assertEquals("T11", ranked.get(0).getTeamId());

        manager.assignTeam(inc.getIncidentId(), "T10", coordinator);
        assertEquals(2, busy.getCurrentWorkload());
        assertEquals(TeamStatus.ASSIGNED, busy.getStatus());

        manager.updateIncidentStatus(inc.getIncidentId(), IncidentStatus.COMPLETED, "Rescued", coordinator);
        assertEquals(1, busy.getCurrentWorkload());
        assertEquals(TeamStatus.AVAILABLE, busy.getStatus());
    }

    @Test
    void testDomainExceptions() throws Exception {
        // 6c: Missing location
        assertThrows(MissingLocationException.class, () ->
                manager.reportIncident("Bird", "Owl", AnimalCondition.INJURED, "  ", 1, true,
                        Collections.emptyList(), "077"));

        // 6d: Invalid team info
        assertThrows(InvalidTeamException.class, () ->
                new RescueTeam("T99", Collections.emptyList(),
                        new HashSet<>(Arrays.asList("Bird")), new HashSet<>(),
                        Collections.emptyList(), 0));

        // 6e: Duplicate incident ID
        RescueIncident inc = new RescueIncident("INC999",
                AnimalFactory.createAnimal("Bird", "Dove"), AnimalCondition.DISPLACED,
                "Park", 1, false, Collections.emptyList(), "077",
                20, PriorityLevel.LOW, IncidentStatus.PENDING_ASSIGNMENT);
        manager.addLoadedIncident(inc);
        assertThrows(DuplicateIdException.class, () -> manager.addLoadedIncident(inc));

        // 6h: Unavailable team & 6i: Missing equipment
        RescueTeam unavail = new RescueTeam("T_OFF", Arrays.asList("John"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Arrays.asList(new Equipment("Climbing Equipment")), TeamStatus.UNAVAILABLE, 1, 0);
        RescueTeam noClimb = new RescueTeam("T_NOEQ", Arrays.asList("Jane"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Arrays.asList(new Equipment("Animal Carrier")), 2);
        manager.registerTeam(unavail);
        manager.registerTeam(noClimb);

        RescueIncident climbInc = manager.reportIncident("Bird", "Kite", AnimalCondition.TRAPPED,
                "Rooftop", 1, true, Arrays.asList("Climbing Equipment"), "077");

        assertThrows(TeamUnavailableException.class, () ->
                manager.assignTeam(climbInc.getIncidentId(), "T_OFF", coordinator));
        assertThrows(MissingEquipmentException.class, () ->
                manager.assignTeam(climbInc.getIncidentId(), "T_NOEQ", coordinator));
    }
    @Test
    void testRegisterTeamCaseInsensitiveLookup() throws Exception {
        RescueTeam lowerTeam = new RescueTeam("t20", Arrays.asList("Kavi"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Collections.emptyList(), 2);
        manager.registerTeam(lowerTeam);
        assertEquals("t20", manager.getTeamById("T20").getTeamId());
        assertThrows(DuplicateIdException.class, () -> manager.registerTeam(lowerTeam));
    }

    @Test
    void testAssignTeamRejectsWrongAnimalCategory() throws Exception {
        RescueTeam birdOnly = new RescueTeam("T_BIRD", Arrays.asList("Saman"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Collections.emptyList(), 2);
        manager.registerTeam(birdOnly);
        RescueIncident mammalInc = manager.reportIncident("Mammal", "Palm Civet", AnimalCondition.INJURED,
                "Main Road", 1, true, Collections.emptyList(), "077-333");
        assertThrows(InvalidTeamException.class, () ->
                manager.assignTeam(mammalInc.getIncidentId(), "T_BIRD", coordinator));
    }

    @Test
    void testCompletedIncidentCannotBeReopenedOrDoubleReleased() throws Exception {
        RescueTeam team = new RescueTeam("T_ONCE", Arrays.asList("Nadeesha"),
                new HashSet<>(Arrays.asList("Bird")), new HashSet<>(Arrays.asList("Bird Handling")),
                Collections.emptyList(), 1);
        manager.registerTeam(team);
        RescueIncident inc = manager.reportIncident("Bird", "Crow", AnimalCondition.INJURED,
                "Highway", 1, true, Collections.emptyList(), "077-444");
        manager.assignTeam(inc.getIncidentId(), "T_ONCE", coordinator);
        manager.updateIncidentStatus(inc.getIncidentId(), IncidentStatus.COMPLETED, "Done", coordinator);
        assertEquals(0, team.getCurrentWorkload());
        assertThrows(IllegalArgumentException.class, () ->
                manager.updateIncidentStatus(inc.getIncidentId(), IncidentStatus.IN_PROGRESS, "Reopen", coordinator));
    }
}
