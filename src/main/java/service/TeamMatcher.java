package service;
import enums.IncidentStatus;
import enums.TeamStatus;
import exception.*;
import model.Equipment;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import java.util.ArrayList;
import java.util.List;

public class TeamMatcher {
    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> teams) {
        List<RescueTeam> suitable = new ArrayList<>();
        if (incident == null || teams == null) return suitable;

        for (RescueTeam team : teams) {
            if (validateTeamSuitability(incident, team)) {
                suitable.add(team);
            }
        }
        for (int i = 1; i < suitable.size(); i++) {
            RescueTeam current = suitable.get(i);
            int currentSlots = current.getFreeSlots();
            int j = i - 1;

            while (j >= 0) {
                RescueTeam previous = suitable.get(j);
                int previousSlots = previous.getFreeSlots();

                if (previousSlots > currentSlots ||
                        (previousSlots == currentSlots &&
                                previous.getTeamId().compareTo(current.getTeamId()) <= 0)) {
                    break;
                }
                suitable.set(j + 1, previous);
                j--;
            }
            suitable.set(j + 1, current);
        }
        return suitable;
    }

    public boolean validateTeamSuitability(RescueIncident incident, RescueTeam team) {
        if (incident == null || team == null || incident.getAnimal() == null) {
            return false;
        }
        return team.getStatus() != TeamStatus.UNAVAILABLE
                && team.getFreeSlots() > 0
                && handlesAnimal(incident, team)
                && hasRequiredEquipment(incident, team)
                && hasRequiredSkills(incident, team);
    }

    private boolean handlesAnimal(RescueIncident incident, RescueTeam team) {
        for (String type : IncidentManager.splitValues(team.getCategories())) {
            if (type.equalsIgnoreCase(incident.getAnimal().toString())) return true;
        }
        return false;
    }

    private boolean hasRequiredSkills(RescueIncident incident, RescueTeam team) {

        List<String> requiredSkills = IncidentManager.splitValues(incident.getRequiredSkills());

        for (String required : requiredSkills) {
            boolean found = false;

            for (String skill : team.getRescueSkills()) {
                if (skill.equalsIgnoreCase(required)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    private boolean hasRequiredEquipment(RescueIncident incident, RescueTeam team) {

        List<String> requiredEquipment =
                IncidentManager.splitValues(incident.getEquipment());

        for (String required : requiredEquipment) {
            boolean found = false;

            for (Equipment item : team.getEquipments()) {
                if (item.getEquipmentName().equalsIgnoreCase(required)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    public boolean assignTeam(RescueIncident incident, RescueTeam team) {
        if (incident == null || incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT
                || incident.getAssignedTeam() != null) {
            throw new InvalidIncidentException("Select a pending incident.");
        }
        if (team == null || team.getStatus() == TeamStatus.UNAVAILABLE || team.getFreeSlots() <= 0) {
            throw new TeamUnavailableException("Team unavailable or at capacity.");
        }
        if (!handlesAnimal(incident, team)) {
            throw new InvalidTeamException("The team cannot handle this animal.");
        }
        if (!hasRequiredEquipment(incident, team)) {
            throw new MissingEquipmentException("Team lacks required equipment.");
        }
        if (!hasRequiredSkills(incident, team)) {
            throw new MissingSkillException("Team lacks required skills.");
        }

        incident.assignedTeam(team);
        incident.setStatus(IncidentStatus.ASSIGNED);
        team.setCurrentWorkload(team.getCurrentWorkLoad() + 1);
        team.setStatus(TeamStatus.ASSIGNED);
        return true;
    }
}