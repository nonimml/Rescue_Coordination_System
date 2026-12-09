package service;

import model.Equipment;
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

    public List<RescueIncident> getIncidents(){
        return incidents;
    }

    public List<RescueTeam> getRescueTeams(){
        return rescueTeams;
    }

    public List<Equipment> getEquipments(){return equipments;}


}
