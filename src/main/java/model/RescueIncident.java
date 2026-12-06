package model;

import enums.IncidentStatus;
import javafx.scene.layout.Priority;

import java.util.List;

public class RescueIncident {
    private String incidentId;
    private Animal animal;
    private String location;
    private int animalCount;
    private boolean immediateDanger;
    private List<Equipment> equipment;
    private Reporter reporter;
    private Priority level;
    private IncidentStatus status;
    private RescueTeam assignedTeam;
    private List<String> skills;

    public RescueIncident(String incidentId,Animal animal,String location,int animalCount,boolean immediateDanger,
                          List<Equipment> equipment,Reporter reporter,List<String> skills,Priority level){
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.equipment = equipment;
        this.reporter = reporter;
        this.skills = skills;
        this.level = level;

    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public int getAnimalCount() {
        return animalCount;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<Equipment> getEquipment() {
        return equipment;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public Priority getLevel() {
        return level;
    }

    public List<String> getSkills() {
        return skills;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public void assignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
}
