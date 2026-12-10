package util;
import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import exception.InvalidIncidentException;
import model.*;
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

    public void loadIncidents(IncidentManager manager)throws InvalidCSVException,IOException {
        Scanner FileReader = new Scanner(INCIDENTSFILE);
        if (FileReader.hasNextLine()) {
            FileReader.nextLine();
        }
        int lineNumber = 1;
        while (FileReader.hasNextLine()) {
            String row = FileReader.nextLine();
            lineNumber++;

            String[] Fields = row.split(",", -1);
            if (Fields.length != 10) {
                throw new InvalidCSVException(
                        "Invalid CSV format");
            }

            String incidentId = Fields[0];
            String animalType = Fields[1];
            AnimalCondition condition = AnimalCondition.valueOf(Fields[2]);
            Animal animal = switch (animalType) {
                case "Bird" -> new Bird(condition);
                case "Mammal" -> new Mammal(condition);
                case "Reptile" -> new Reptile(condition);
                default -> throw new InvalidCSVException("Unknown animal");
            };
            String location = Fields[3];
            int animalCount = Integer.parseInt(Fields[4]);
            boolean immediateDanger = Boolean.parseBoolean(Fields[5]);
            String specialRequirements = Fields[6];
            String[] values = Fields[7].split(":");
            Reporter reporter = new Reporter(values[0].trim(),Integer.parseInt(values[1].trim()));
            PriorityLevel priorityLevel = PriorityLevel.valueOf(Fields[8]);
            IncidentStatus status = IncidentStatus.valueOf(Fields[9]);
            RescueIncident incident = new RescueIncident(
                    incidentId,animal,condition,location,animalCount,immediateDanger,specialRequirements,reporter,priorityLevel,status
            );
            manager.getIncidents().add(incident);

        }
    }

    public void writeIncident(IncidentManager inc) throws InvalidCSVException,IOException{
            try (FileWriter incidentWriter = new FileWriter(INCIDENTSFILE)){
                incidentWriter.write("incidentId,animalType,Animal Condition,location,animalCount,immediateDanger," +
                        "Special equipments,reporter,Priority level,status\n");
                List<RescueIncident> rescueIncidents = inc.getIncidents();
                for (int i = 0; i < rescueIncidents.size(); i++) {
                    RescueIncident incident = rescueIncidents.get(i);
                    incidentWriter.write(incident.toString() + "\n");
                }
            }
    }

    public List<Equipment> loadEquipments() throws IOException {
        List<Equipment> equipments = new ArrayList<>();
        try (Scanner reader = new Scanner(new FileReader(EQUIPMENTS))) {
            if (reader.hasNextLine()) {
                reader.nextLine();
            }
            while (reader.hasNextLine()) {
                String row = reader.nextLine();
                if (row.isBlank()) continue;
                String[] fields = row.split(",", -1);
                if (fields.length != 3) {
                    throw new IOException("Invalid equipment row: " + row);
                }
                equipments.add(new Equipment(fields[0].trim(), fields[1].trim(), fields[2].trim()
                ));
            }
        }
        return equipments;
    }

    public void saveRescueTeams(IncidentManager inc)throws InvalidCSVException, IOException {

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
