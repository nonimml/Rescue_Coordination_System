package model;

import enums.TeamStatus;
import service.IncidentManager;

import java.util.List;

public class RescueTeam {
    private String teamId;
    private List<String> members;
    private String Categories;
    private List<String> rescueSkills;
    private List<Equipment> equipments;
    private TeamStatus status;
    private  int maxSimultaneousIncidents;
    private int currentWorkLoad;

    public RescueTeam(String teamId, List<String> members, String categories,
                      List<String> rescueSkills, List<Equipment> equipments,
                      TeamStatus status, int maxSimultaneousIncidents,
                      int currentWorkLoad){
        this.teamId = teamId;
        this.members = members;
        this.Categories = categories;
        this.rescueSkills = rescueSkills;
        this.equipments = equipments;
        this.setStatus(status);
        this.setCurrentWorkload(currentWorkLoad);
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
    }

    public RescueTeam(String teamId, List<String> members, String categories,
                      List<String> rescueSkills, List<Equipment> equipments,
                      TeamStatus status,
                      int currentWorkLoad){
        this.teamId = teamId;
        this.members = members;
        this.Categories = categories;
        this.rescueSkills = rescueSkills;
        this.equipments = equipments;
        this.setStatus(status);
        this.setCurrentWorkload(currentWorkLoad);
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

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public void setCurrentWorkload(int workload) {
        this.currentWorkLoad = workload;
    }

    public int getFreeSlots() {
        return Math.max(0, maxSimultaneousIncidents - currentWorkLoad);
    }

    public String getMemberNames() {
        return String.join("; ", members);
    }

    public String getSkills() {
        return String.join("; ", rescueSkills);
    }

    public String getEquipmentNames() {
        String names = "";

        for (int i = 0; i < equipments.size(); i++) {
            names += equipments.get(i).getEquipmentName();

            if (i < equipments.size() - 1) {
                names += "; ";
            }
        }

        return names;
    }

    public String getLoad() {
        return currentWorkLoad + " / " + maxSimultaneousIncidents;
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
                equipmentData + "," + status + "," + maxSimultaneousIncidents + "," + currentWorkLoad;
    }


}
