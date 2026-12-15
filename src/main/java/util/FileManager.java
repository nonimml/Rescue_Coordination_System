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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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

    public void saveData(IncidentManager inc)throws InvalidCSVException, IOException {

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

    private List<String[]> readRows(Path file, int min, int max) throws IOException, InvalidCSVException {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) return rows;

        List<String> lines = Files.readAllLines(file);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;
            String[] fields = splitRow(line);
            if (fields.length < min || fields.length > max) {
                throw new InvalidCSVException(file + " has invalid columns at line " + (i + 1));
            }
            rows.add(fields);
        }
        return rows;
    }

    private String[] splitRow(String line) throws InvalidCSVException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                fields.add(field.toString().trim());
                field.setLength(0);
            } else {
                field.append(ch);
            }
        }
        if (quoted) throw new InvalidCSVException("Missing closing quote in CSV row.");
        fields.add(field.toString().trim());
        return fields.toArray(new String[0]);
    }

    private String row(Object... values) {
        List<String> fields = new ArrayList<>();
        for (Object value : values) {
            String text = String.valueOf(value);
            if (text.contains(",") || text.contains("\"")) {
                text = "\"" + text.replace("\"", "\"\"") + "\"";
            }
            fields.add(text);
        }
        return String.join(",", fields);
    }

    private void writeRows(Path file, List<String> rows) throws IOException {
        Files.createDirectories(data);
        Path temp = Files.createTempFile(data, "save-", ".tmp");
        try {
            Files.write(temp, rows);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }


}
