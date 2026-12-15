package model;

import enums.IncidentStatus;
import enums.PriorityLevel;

public class RescueReport {

    private String incidentId;
    private String animal;
    private String location;
    private String teamId;
    private PriorityLevel level;
    private IncidentStatus status;

    public RescueReport(String incidentId, String animal,
                        String location, String teamId,
                        PriorityLevel level, IncidentStatus status) {

        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.teamId = teamId;
        this.level = level;
        this.status = status;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public String getTeamId() {
        return teamId;
    }

    public PriorityLevel getLevel() {
        return level;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public String getGroup() {
        if (status == IncidentStatus.COMPLETED) {
            return "Completed";
        }

        if (status == IncidentStatus.CANCELLED) {
            return "Cancelled";
        }

        return "Pending";
    }
}
