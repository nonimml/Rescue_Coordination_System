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

    private final Path data = Path.of("data");
    private final Path INCIDENTSFILE = data.resolve("incidents.csv");
    private final Path TEAMSFILE = data.resolve("teams.csv");
    private final Path REPORTSFILE = data.resolve("equipments.csv");
    private final Path EQUIPMENTS = data.resolve("reports.csv");


    public IncidentManager loadStartupData() throws IOException, InvalidCSVException {
        Files.createDirectories(data);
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

    public List<Equipment> loadEquipments() throws IOException, InvalidCSVException {
        List<Equipment> items = new ArrayList<>();
        for (String[] fields : readRows(EQUIPMENTS, 3, 4)) {
            String type = "";
            if (fields.length == 4) type = fields[3];
            items.add(new Equipment(fields[0], fields[1], fields[2], type));
        }
        return items;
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
        for (String[] fields : readRows(TEAMSFILE, 7, 8)) {
            try {
                List<String> members = IncidentManager.splitValues(fields[1]);
                List<String> skills = IncidentManager.splitValues(fields[3]);
                List<Equipment> items = manager.equipmentFor(fields[4], fields[2], fields[3]);
                TeamStatus status = TeamStatus.valueOf(fields[5]);
                int capacity = Integer.parseInt(fields[6]);
                int workload = 0;
                if (fields.length == 8) workload = Integer.parseInt(fields[7]);

                RescueTeam team = new RescueTeam(fields[0], members, fields[2], skills,
                        items, status, capacity, workload);
                manager.loadTeam(team);
            } catch (RuntimeException e) {
                throw new InvalidCSVException("Check team " + fields[0] + ". " + e.getMessage());
            }
        }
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

    private boolean readDanger(String value) {
        if ("yes".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value)) return true;
        if ("no".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) return false;
        throw new IllegalArgumentException("Immediate danger must be Yes or No.");
    }

    private Reporter readReporter(String details) {
        int separator = details.lastIndexOf(':');
        if (separator < 0) throw new IllegalArgumentException("Use name : phone for the reporter.");
        String name = details.substring(0, separator).trim();
        String phone = details.substring(separator + 1).trim();
        return new Reporter(name, phone);
    }




}
