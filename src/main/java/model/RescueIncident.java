package model;

import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;


public class RescueIncident {
    private String incidentId;
    private Animal animal;
    private AnimalCondition condition;
    private String location;
    private int animalCount;
    private boolean immediateDanger;
    private String equipment;
    private Reporter reporter;
    private PriorityLevel level;
    private IncidentStatus status;
    private RescueTeam assignedTeam;
    private String requiredSkills = "";
    private int score;

    public RescueIncident(String incidentId, Animal animal,AnimalCondition condition, String location, int animalCount, boolean immediateDanger,
                          String equipment, Reporter reporter, PriorityLevel level,IncidentStatus status){
        this.incidentId = incidentId;
        this.animal = animal;
        this.condition = condition;
        this.location = location;
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.equipment = equipment;
        this.reporter = reporter;
        this.level = level;
        this.status = status;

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

    public String getEquipment() {
        return equipment;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public PriorityLevel getLevel() {
        return level;
    }

    public AnimalCondition getCondition() {
        return condition;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }
    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public int getScore() {
        return score;
    }

    public void setPriority(int score, PriorityLevel level) {
        this.score = score;
        this.level = level;
    }

    public String getTeamId() {
        if (assignedTeam == null) {
            return "";
        }
        return assignedTeam.getTeamId();
    }

    public boolean isActive() {
        return status == IncidentStatus.ASSIGNED ||
                status == IncidentStatus.IN_PROGRESS;
    }

    public void assignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    @Override
    public String toString(){
        return incidentId + "," + animal + "," + condition +","+location+","+animalCount+","+immediateDanger+","+
                equipment + "," + reporter + "," + level + "," + status;
    }
}
