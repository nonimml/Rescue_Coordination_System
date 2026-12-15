package service;

import exception.DuplicateIncidentIdException;
import exception.InvalidIncidentException;
import exception.InvalidTeamException;
import exception.MissingLocationException;
import model.Equipment;
import model.Reporter;
import model.RescueIncident;
import model.RescueTeam;
import util.FileManager;
import java.util.*;

public class IncidentManager {

    private List<RescueIncident> incidents;
    private List<RescueTeam> rescueTeams;
    private  List<Equipment> equipments;
    private PriorityCalculator priorityCalculator;
    private TeamMatcher teamMatcher;
    private FileManager fileManager;

    public IncidentManager() {

        this.incidents = new ArrayList<>();
        this.rescueTeams = new ArrayList<>();
        this.equipments = new ArrayList<>();
    }

    public void reportIncident(RescueIncident incident){
        incidents.add(incident);
    }

    public void addTeam(RescueTeam team) {
        if (team.getMaxSimultaneousIncidents() < 1) {
            throw new InvalidTeamException("Enter a positive maximum capacity.");
        }
        loadTeam(team);
    }

    public List<RescueIncident> getIncidents(){
        return incidents;
    }

    public List<RescueTeam> getRescueTeams(){
        return rescueTeams;
    }

    public List<Equipment> getEquipments(){
        return equipments;
    }

    public RescueTeam findTeam(String id) {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equalsIgnoreCase(id)) return team;
        }
        return null;
    }

    public String generateIncidentId() {
        int largest = 0;
        for (RescueIncident incident : incidents) {
            String id = incident.getIncidentId();
            if (id.matches("(?i)INC[0-9]+")) {
                largest = Math.max(largest, Integer.parseInt(id.substring(3)));
            }
        }
        return String.format(Locale.ROOT, "INC%04d", Math.incrementExact(largest));
    }

    public String generateTeamId(String category) {
        int number = rescueTeams.size() + 1;
        String id;
        do {
            id = String.format(Locale.ROOT, "%s%03d", category.substring(0, 1), number++);
        } while (findTeam(id) != null);
        return id;
    }

    public static List<String> splitValues(String text) {
        List<String> values = new ArrayList<>();
        for (String part : text.split("[,;]")) {
            if (!part.isBlank()) values.add(part.trim());
        }
        return values;
    }

    public List<Equipment> equipmentFor(String names, String categories, String skills) {
        List<Equipment> items = new ArrayList<>();
        for (String name : splitValues(names)) {
            Equipment found = null;
            for (Equipment item : equipments) {
                if (name.equalsIgnoreCase(item.getEquipmentName())
                        && categories.equalsIgnoreCase(item.getAnimalCategory())) {
                    found = item;
                    break;
                }
            }
            if (found == null) {
                Set<String> ids = new HashSet<>();
                for (Equipment item : equipments) ids.add(item.getEquipmentId());
                int number = equipments.size() + 1;
                String id;
                do {
                    id = String.format(Locale.ROOT, "E%04d", number++);
                } while (ids.contains(id));
                found = new Equipment(id, name, categories, skills);
                equipments.add(found);
            }
            items.add(found);
        }
        return items;
    }

    public void loadTeam(RescueTeam team) {
        int capacity = team.getMaxSimultaneousIncidents();
        if (team.getTeamId().isBlank() || findTeam(team.getTeamId()) != null
                || team.getMembers().isEmpty() || team.getStatus() == null
                || splitValues(team.getCategories()).isEmpty() || team.getCurrentWorkLoad() < 0
                || capacity < 0 || (capacity > 0 && team.getCurrentWorkLoad() > capacity)) {
            throw new InvalidTeamException("Check the team ID, members, category, capacity and workload.");
        }
        for (String category : splitValues(team.getCategories())) {
            if (!category.matches("(?i)Bird|Mammal|Reptile")) {
                throw new InvalidTeamException("Unknown animal category: " + category);
            }
        }
        teams.add(team);
    }

    public void reportIncident(RescueIncident incident) {
        String id = incident.getIncidentId();
        if (id.isBlank()) throw new InvalidIncidentException("Missing incident ID.");
        for (RescueIncident saved : incidents) {
            if (saved.getIncidentId().equalsIgnoreCase(id)) {
                throw new DuplicateIncidentIdException("Duplicate incident ID " + id);
            }
        }
        if (incident.getLocation().isBlank()) {
            throw new MissingLocationException("Enter the incident location.");
        }
        if (incident.getAnimalCount() < 1 || incident.getCondition() == null) {
            throw new InvalidIncidentException("Select a condition and enter a positive animal count.");
        }
        Reporter reporter = incident.getReporter();
        if (reporter.getName().isBlank() || !reporter.getMobileNumber().matches("\\+?[0-9]{9,15}")) {
            throw new InvalidIncidentException("Enter a reporter name and a valid phone number.");
        }
        incidents.add(incident);
    }

    public int activeCount(RescueTeam team) {
        int count = 0;
        for (RescueIncident incident : incidents) {
            if (incident.getAssignedTeam() == team && incident.isActive()) count++;
        }
        return count;
    }



}
