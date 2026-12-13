package service;
import enums.IncidentStatus;
import enums.TeamStatus;
import model.Equipment;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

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
}