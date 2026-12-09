package util;
import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import model.Equipment;
import model.Reporter;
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
            String specialRequirements = Fields[7];
            String[] values = Fields[8].split(":");
            Reporter reporter = new Reporter(values[0],Integer.parseInt(values[1]));
            PriorityLevel priorityLevel = PriorityLevel.valueOf(Fields[10]);
            IncidentStatus status = IncidentStatus.valueOf(Fields[11]);


        }
    }

    public void writeIncident(IncidentManager inc) throws InvalidCSVException,IOException{
            try (FileWriter incidentWriter = new FileWriter(INCIDENTSFILE)){
                incidentWriter.write("incidentId,animalType,location,animalCount,immediateDanger," +
                        "Special equipments,reporter,Priority level,status\n");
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
                    + "equipments,status,maxCap\n");

            for (RescueTeam team : inc.getRescueTeams()) {
                teamWriter.write(team.toString() + "\n");
            }

            equipmentWriter.write("Id,Name,Animal Category\n");
            for (Equipment equipment : inc.getEquipments()) {
                equipmentWriter.write(equipment.getEquipmentId() + ","
                        + equipment.getEquipmentName() + ","
                        + equipment.getAnimalCategory() + "\n");
            }
        }

    }
}
