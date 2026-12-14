package util;
import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import enums.TeamStatus;
import exception.InvalidCSVException;
import model.*;
import service.IncidentManager;
import service.PriorityCalculator;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileManager {
    private File INCIDENTSFILE = new File("data/incidents.csv");
    private File TEAMSFILE = new File("data/teams.csv");
    private File REPORTSFILE = new File("data/reports.csv");
    private File EQUIPMENTS = new File("data/equipments.csv");

    public IncidentManager loadStartupData() throws IOException {
        Files.createDirectories(INCIDENTSFILE.getParentFile().toPath());
        IncidentManager manager = new IncidentManager();
        manager.getEquipments().addAll(loadEquipments());
        loadTeams(manager);
        loadIncidents(manager);
        PriorityCalculator.calculateAll(manager.getIncidents());
        return manager;
    }

    private List<CSVRecord> read(File file) throws IOException {
        if (!file.exists()) return new ArrayList<>();

        try (CSVParser parser = CSVParser.parse(file, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            List<CSVRecord> rows = parser.getRecords();
            if (!rows.isEmpty()) rows.remove(0); // Skip the header
            return rows;
        }
    }

    private boolean yesNo(String value) {
        return value.trim().equalsIgnoreCase("yes") || Boolean.parseBoolean(value.trim());
    }


    public void loadIncidents(IncidentManager manager)throws InvalidCSVException,IOException {
        try(Scanner FileReader = new Scanner(INCIDENTSFILE)){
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
                Reporter reporter = new Reporter(values[0].trim(), Integer.parseInt(values[1].trim()));
                PriorityLevel priorityLevel = PriorityLevel.valueOf(Fields[8]);
                IncidentStatus status = IncidentStatus.valueOf(Fields[9]);
                RescueIncident incident = new RescueIncident(
                        incidentId, animal, condition, location, animalCount, immediateDanger, specialRequirements, reporter, priorityLevel, status
                );
                manager.getIncidents().add(incident);
            }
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
                if (fields.length != 4) {
                    throw new IOException();
                }
                equipments.add(new Equipment(
                        fields[0].trim(), fields[1].trim(), fields[2].trim(), fields[3].trim()
                ));
            }
        }
        return equipments;
    }

    private void replaceEquipmentFile(List<Equipment> equipments) throws IOException {
        try (FileWriter writer = new FileWriter(EQUIPMENTS, false)) {
            writer.write("Id,Name,Animal Category,Type\n");

            for (Equipment item : equipments) {
                writer.write(String.join(",",
                        item.getEquipmentId(),
                        item.getEquipmentName(),
                        item.getAnimalCategory(),
                        item.getType()));
                writer.write("\n");
            }
        }
    }

    public void saveRescueTeams(IncidentManager inc)throws InvalidCSVException, IOException {

        try (FileWriter teamWriter = new FileWriter(TEAMSFILE);
             FileWriter equipmentWriter = new FileWriter(EQUIPMENTS)) {

            teamWriter.write("teamId,members,categories,rescueSkills,"
                    + "equipments,status,maxCap,Workload\n");

            for (RescueTeam team : inc.getRescueTeams()) {
                teamWriter.write(team.toString() + "\n");
            }
            equipmentWriter.write("Id,Name,Animal Category,Type\n");
            for (Equipment equipment : inc.getEquipments()) {
                equipmentWriter.write(String.join(",",
                        equipment.getEquipmentId(),
                        equipment.getEquipmentName(),
                        equipment.getAnimalCategory(),
                        equipment.getType()
                ) + "\n");
            }
        }
    }

    public void loadTeams(IncidentManager manager) throws IOException, InvalidCSVException {
        List<RescueTeam> teams = new ArrayList<>();
        List<Equipment> equipments = new ArrayList<>();

        try (Scanner reader = new Scanner(new FileReader(TEAMSFILE))) {
            if (!reader.hasNextLine()) {
                throw new InvalidCSVException("teams.csv is missing its header.");
            }
            reader.nextLine(); // Skip the header

            int lineNumber = 1;
            while (reader.hasNextLine()) {
                String row = reader.nextLine();
                lineNumber++;
                if (row.isBlank()) continue;

                String[] fields = row.split(",", -1);
                if (fields.length != 8) {
                    throw new InvalidCSVException("Expected 7 columns at line " + lineNumber);
                }

                String teamId = fields[0].trim();
                List<String> members = splitTeamValues(fields[1]);
                String animalCategory = fields[2].trim();
                List<String> skills = splitTeamValues(fields[3]);
                String equipmentType = String.join("; ", skills);

                List<Equipment> teamEquipment = new ArrayList<>();
                for (String name : splitTeamValues(fields[4])) {
                    String equipmentId = manager.generateID(equipments);
                    Equipment item = new Equipment(equipmentId, name, animalCategory, equipmentType);
                    teamEquipment.add(item);
                    equipments.add(item);
                }

                try {
                    TeamStatus status = TeamStatus.valueOf(fields[5].trim());
                    int maxincidents = Integer.parseInt(fields[6].trim());
                    int workload = Integer.parseInt(fields[7].trim());
                    teams.add(new RescueTeam(teamId, members, animalCategory,
                            skills, teamEquipment, status,maxincidents,workload));
                } catch (IllegalArgumentException e) {
                    throw new InvalidCSVException("Invalid status or workload at line " + lineNumber);
                }
            }

        }

        replaceEquipmentFile(equipments);

        manager.getRescueTeams().clear();
        manager.getRescueTeams().addAll(teams);
        manager.getEquipments().clear();
        manager.getEquipments().addAll(equipments);
    }

    private List<String> splitTeamValues(String field) {
        List<String> values = new ArrayList<>();

        for (String part : field.split(";")) {
            String value = part.trim();
            if (!value.isEmpty()) {
                values.add(value);
            }
        }

        return values;
    }
}
