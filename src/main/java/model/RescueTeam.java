package model;

import enums.TeamStatus;

import java.util.List;

public class RescueTeam {
    private String teamId;
    private List<String> members;
    private String Categories;
    private List<String> rescueSkills;
    private List<Equipment> equipments;
    private TeamStatus status;
    private int currentWorkLoad;

    public RescueTeam(String teamId,List<String> members,String Categories,
                      List<String> rescueSkills,
                      List<Equipment> equipments,
                      TeamStatus status,
                      int currentWorkLoad){
        this.teamId = teamId;
        this.members = members;
        this.Categories = Categories;
        this.rescueSkills = rescueSkills;
        this.equipments = equipments;
        this.setStatus(status);
        this.currentWorkLoad = currentWorkLoad;

    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return members;
    }

    public String getCategories() {
        return Categories;
    }

    public int getCurrentWorkLoad() {
        return currentWorkLoad;
    }

    public TeamStatus getStatus() {
        return status;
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

    @Override
    public String toString() {
        String equipmentData = "";
        for (int i = 0; i < equipments.size(); i++) {
            equipmentData += equipments.get(i).getEquipmentName();
            if (i < equipments.size() - 1) {
                equipmentData += ";";
            }
        }
        return teamId + "," +String.join(";", members) + "," +String.join(";", Categories) + "," +String.join(";", rescueSkills) + "," +
                equipmentData + "," +
                status + "," +
                currentWorkLoad;
    }


}
