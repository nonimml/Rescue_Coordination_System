import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import enums.TeamStatus;
import exception.DuplicateIncidentIdException;
import exception.MissingLocationException;
import exception.TeamUnavailableException;
import model.Bird;
import model.Equipment;
import model.Reporter;
import model.RescueIncident;
import model.RescueTeam;
import org.junit.Test;
import service.IncidentManager;
import service.PriorityCalculator;
import service.TeamMatcher;

import java.util.List;

import static org.junit.Assert.*;

public class JUnitTest {

    @Test
    public void injuredAnimalInDangerScoresTen() {
        PriorityCalculator calculator = new PriorityCalculator();

        int expected = 10;
        int actual = calculator.calculatePriority(AnimalCondition.INJURED, true, 1);

        assertEquals(expected, actual);
    }

    @Test
    public void criticalPriorityStartsAtNine() {
        PriorityCalculator calculator = new PriorityCalculator();

        assertEquals(PriorityLevel.HIGH, calculator.classifyPriority(8));
        assertEquals(PriorityLevel.CRITICAL, calculator.classifyPriority(9));
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroAnimalsIsInvalid() {
        PriorityCalculator calculator = new PriorityCalculator();

        calculator.calculatePriority(AnimalCondition.TRAPPED, false, 0);
    }

    @Test
    public void nextIdUsesTheLargestIncidentNumber() {
        IncidentManager manager = new IncidentManager();
        manager.reportIncident(createIncident("INC0007", "Colombo"));
        manager.reportIncident(createIncident("INC0002", "Kandy"));

        assertEquals("INC0008", manager.generateIncidentId());
    }

    @Test(expected = DuplicateIncidentIdException.class)
    public void duplicateIncidentIdIsRejected() {
        IncidentManager manager = new IncidentManager();
        manager.reportIncident(createIncident("INC0001", "Colombo"));

        manager.reportIncident(createIncident("INC0001", "Kandy"));
    }

    @Test(expected = MissingLocationException.class)
    public void blankLocationIsRejected() {
        IncidentManager manager = new IncidentManager();

        manager.reportIncident(createIncident("INC0001", "   "));
    }

    @Test
    public void assigningTeamUpdatesIncidentAndWorkload() {
        TeamMatcher matcher = new TeamMatcher();
        RescueIncident incident = createIncident("INC0001", "Colombo");
        RescueTeam team = createTeam(0);

        boolean assigned = matcher.assignTeam(incident, team);

        assertTrue(assigned);
        assertSame(team, incident.getAssignedTeam());
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertEquals(1, team.getCurrentWorkLoad());
    }

    @Test(expected = TeamUnavailableException.class)
    public void teamAtCapacityCannotTakeAnotherIncident() {
        TeamMatcher matcher = new TeamMatcher();
        RescueIncident incident = createIncident("INC0001", "Colombo");
        RescueTeam team = createTeam(2); // Both slots are occupied.

        matcher.assignTeam(incident, team);
    }

    @Test
    public void calculateAllUpdatesEvenAndOddRows() {
        RescueIncident first = createIncident("INC0001", "Colombo");
        RescueIncident second = new RescueIncident(
                "INC0002", new Bird(AnimalCondition.INJURED), AnimalCondition.INJURED,
                "Kandy", 1, true, "Net", new Reporter("Test Reporter", "0770000000"),
                null, IncidentStatus.PENDING_ASSIGNMENT
        );
        RescueIncident third = createIncident("INC0003", "Galle");

        PriorityCalculator.calculateAll(List.of(first, second, third));

        assertEquals(4, first.getScore());
        assertEquals(10, second.getScore());
        assertEquals(4, third.getScore());
        assertEquals(PriorityLevel.MEDIUM, first.getLevel());
        assertEquals(PriorityLevel.CRITICAL, second.getLevel());
        assertEquals(PriorityLevel.MEDIUM, third.getLevel());
    }

    private RescueIncident createIncident(String id, String location) {
        Bird bird = new Bird(AnimalCondition.TRAPPED);
        Reporter reporter = new Reporter("Test Reporter", "0770000000");

        RescueIncident incident = new RescueIncident(
                id, bird, AnimalCondition.TRAPPED, location, 1, false,
                "Net", reporter, null, IncidentStatus.PENDING_ASSIGNMENT
        );
        incident.setRequiredSkills("Climbing");
        return incident;
    }

    private RescueTeam createTeam(int workload) {
        Equipment net = new Equipment("E0001", "Net", "Bird", "Climbing");
        TeamStatus status = TeamStatus.AVAILABLE;
        if (workload > 0) {
            status = TeamStatus.ASSIGNED;
        }

        return new RescueTeam(
                "B001", List.of("Sam"), "Bird", List.of("Climbing"),
                List.of(net), status, 2, workload
        );
    }
}
