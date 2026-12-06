package service;

import model.RescueIncident;
import model.RescueTeam;
import util.FileManager;
import java.util.*;

public class IncidentManager {

    private List<RescueIncident> Incidents;
    private List<RescueTeam> RescueTeams;
    private PriorityCalculator priorityCalculator;
    private TeamMatcher teamMatcher;
    private FileManager fileManager;

    public IncidentManager(){
        this.Incidents = new ArrayList<>();
        this.RescueTeams = new ArrayList<>();
    }

    public void reportIncident(RescueIncident incident){
        Incidents.add(incident);
    }

    public List<RescueIncident> getIncidents(){
        return Incidents;
    }


}
