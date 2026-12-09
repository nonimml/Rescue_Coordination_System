package util;
import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import model.Equipment;
import model.RescueIncident;
import model.RescueTeam;
import service.IncidentManager;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileManager {
    private File INCIDENTSFILE = new File("data/incidents.csv");
    private File TEAMSFILE = new File("data/teams.csv");
    private File REPORTSFILE = new File("data/reports.csv");
    private File EQUIPMENTS = new File("data/equipments.csv");

    public void loadIncidents()throws InvalidCSVException,IOException {
        Scanner FileReader = new Scanner(INCIDENTSFILE);
        while (FileReader.hasNextLine()){
            String[] Fields = FileReader.nextLine().split(",",-1);
            if (Fields.length != 12) {
                throw new InvalidCSVException(
                        "Invalid CSV format: ");
            }

            String incidentId = Fields[0];
            String animalType = Fields[1];
            AnimalCondition condition = AnimalCondition.valueOf(Fields[2]);
            String location = Fields[3];
            int animalCount = Integer.parseInt(Fields[4]);
            boolean immediateDanger = Boolean.parseBoolean(Fields[5]);
            int environmentalRisk = Integer.parseInt(Fields[6]);
            String specialRequirements = Fields[7];
            String reporterContact = Fields[8];
            int priorityScore = Integer.parseInt(Fields[9]);
            PriorityLevel priorityLevel = PriorityLevel.valueOf(Fields[10]);
            IncidentStatus status = IncidentStatus.valueOf(Fields[11]);


        }
    }

    public void writeIncident(IncidentManager inc) throws InvalidCSVException,IOException{
            try (FileWriter incidentWriter = new FileWriter(INCIDENTSFILE)){
                incidentWriter.write("incidentId,animalType,location,animalCount,immediateDanger," +
                        "Special equipments,reporter,Priority level\n");
                List<RescueIncident> rescueIncidents = inc.getIncidents();
                for (int i = 0; i < rescueIncidents.size(); i++) {
                    RescueIncident incident = rescueIncidents.get(i);
                    incidentWriter.write(incident.toString() + "\n");
                }
            }
    }


    public void assignedTeam(IncidentManager inc)throws InvalidCSVException, IOException {

        try (FileWriter teamWriter = new FileWriter(TEAMSFILE);
             FileWriter equipmentWriter = new FileWriter(EQUIPMENTS)) {

            teamWriter.write("teamId,members,categories,rescueSkills,"
                    + "equipmentIds,location,status,maxCap,currentWorkLoad\n");

            equipmentWriter.write("Id,Name,Animal Category\n");

            List<RescueTeam> teams = inc.getRescueTeams();
            List<String> savedEquipmentIds = new ArrayList<>();

            for (int i = 0; i < teams.size(); i++) {
                RescueTeam team = teams.get(i);
                teamWriter.write(team.toString() + "\n");
                List<Equipment> equipments = team.getEquipments();
                for (int j = 0; j < equipments.size(); j++) {
                    Equipment equipment = equipments.get(j);
                    if (!savedEquipmentIds.contains(equipment.getEquipmentId())) {
                        equipmentWriter.write(
                                equipment.getEquipmentId() + "," +
                                        equipment.getEquipmentName() + ","+
                                        equipment.getAnimalCategory()+"\n"
                        );
                        savedEquipmentIds.add(equipment.getEquipmentId());
                    }
                }
            }
        }

    }



}
