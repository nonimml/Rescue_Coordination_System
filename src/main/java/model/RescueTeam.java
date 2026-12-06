package model;

import enums.TeamStatus;

import java.util.List;

public class RescueTeam {
    private String teamId;
    private List<String> members;
    private List<String> Categories;
    private List<String> rescueSkills;
    private List<Equipment> equipments;
    private String location;
    private TeamStatus status;
    private int maxCap;
    private int currentWorkLoad;

    public RescueTeam(String teamId,List<String> members,List<String> Categories,List<String> rescueSkills,List<Equipment> equipments,String location,
                          TeamStatus status,
                          int maxCap,
                          int currentWorkLoad){
        this.teamId = teamId;
        this.members = members;
        this.Categories = Categories;
        this.rescueSkills = rescueSkills;
        this.equipments = equipments;
        this.location = location;
        this.setStatus(status);
        this.maxCap = maxCap;
        this.currentWorkLoad = currentWorkLoad;

    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return members;
    }

    public List<String> getCategories() {
        return Categories;
    }

    public int getCurrentWorkLoad() {
        return currentWorkLoad;
    }

    public int getMaxCap() {
        return maxCap;
    }

    public TeamStatus getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public List<Equipment> getEquipments() {
        return equipments;
    }

    public List<String> getRescueSkills() {
        return rescueSkills;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }


}
