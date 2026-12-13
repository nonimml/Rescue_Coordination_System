package model;
import enums.IncidentStatus;
import enums.TeamStatus;
import exception.InvalidIncidentException;
import exception.InvalidTeamException;
import service.IncidentManager;
import service.TeamMatcher;
import java.util.List;

public class RescueCoordinator {
    private final IncidentManager manager;
    private final TeamMatcher teamMatcher = new TeamMatcher();

    public RescueCoordinator(IncidentManager manager) {
        this.manager = manager;
    }

    public List<RescueTeam> findSuitableTeams(RescueIncident incident) {
        if (incident == null || incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            return List.of();
        }
        return teamMatcher.findSuitableTeams(incident, manager.getRescueTeams());
    }

    public boolean assignTeam(RescueIncident incident, String teamId) {
        RescueTeam team = manager.findTeam(teamId);
        if (team == null) throw new InvalidTeamException("Select an existing team.");
        return teamMatcher.assignTeam(incident, team);
    }

    public void updateStatus(RescueIncident incident, IncidentStatus next) {
        if (incident.getStatus() == IncidentStatus.ASSIGNED && next == IncidentStatus.IN_PROGRESS) {
            incident.setStatus(next);
            return;
        }
        if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT && next == IncidentStatus.CANCELLED) {
            incident.setStatus(next);
            return;
        }
        if (!incident.isActive() || (next != IncidentStatus.COMPLETED && next != IncidentStatus.CANCELLED)) {
            throw new InvalidIncidentException("Invalid status change.");
        }
        RescueTeam team = incident.getAssignedTeam();
        team.setCurrentWorkload(team.getCurrentWorkLoad() - 1);
        if (team.getCurrentWorkLoad() == 0 && team.getStatus() != TeamStatus.UNAVAILABLE) {
            team.setStatus(TeamStatus.AVAILABLE);
        }
        incident.setStatus(next);
    }

}
