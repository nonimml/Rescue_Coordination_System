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
    private final Path EQUIPMENTS = data.resolve("equipments.csv");
    private final Path REPORTSFILE = data.resolve("reports.csv");


    public IncidentManager loadStartupData() throws IOException, InvalidCSVException {
        Files.createDirectories(data);
        IncidentManager manager = new IncidentManager();
        manager.getEquipments().addAll(loadEquipments());
        loadTeams(manager);
        loadIncidents(manager);
        PriorityCalculator.calculateAll(manager.getIncidents());
        return manager;
    }


    public void loadIncidents(IncidentManager manager) throws IOException, InvalidCSVException {
        for (String[] fields : readRows(INCIDENTSFILE, 10, 14)) {
            try {
                AnimalCondition condition = AnimalCondition.valueOf(fields[2]);
                Animal animal = Animal.create(fields[1], condition);
                int count = Integer.parseInt(fields[4]);
                boolean danger = readDanger(fields[5]);
                Reporter reporter = readReporter(fields[7]);
                PriorityLevel level = PriorityLevel.valueOf(fields[8]);
                IncidentStatus status = IncidentStatus.valueOf(fields[9]);
                RescueIncident incident = new RescueIncident(fields[0], animal, condition,
                        fields[3], count, danger, fields[6], reporter, level, status);

                if (fields.length > 10 && !fields[10].isEmpty()) {
                    RescueTeam team = manager.findTeam(fields[10]);
                    if (team == null) throw new IllegalArgumentException("Unknown team " + fields[10]);
                    incident.assignedTeam(team);
                } else if (incident.isActive()) {
                    incident.setStatus(IncidentStatus.PENDING_ASSIGNMENT);
                }
                if (fields.length > 11) incident.setRequiredSkills(fields[11]);
                manager.reportIncident(incident);
            } catch (RuntimeException e) {
                throw new InvalidCSVException("Check incident " + fields[0] + ". " + e.getMessage());
            }
        }
        for (RescueTeam team : manager.getRescueTeams()) {
            int active = manager.activeCount(team);
            if (active > team.getCurrentWorkLoad()) team.setCurrentWorkload(active);
            if (team.getCurrentWorkLoad() > 0 && team.getStatus() == TeamStatus.AVAILABLE) {
                team.setStatus(TeamStatus.ASSIGNED);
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

    public void saveData(IncidentManager manager) throws IOException {
        List<String> items = new ArrayList<>();
        items.add("Id,Name,Animal Category,Type");
        for (Equipment item : manager.getEquipments()) {
            items.add(row(item.getEquipmentId(), item.getEquipmentName(),
                    item.getAnimalCategory(), item.getType()));
        }

        List<String> teams = new ArrayList<>();
        teams.add("teamId,members,categories,rescueSkills,equipments,status,maxCap,workload");
        for (RescueTeam team : manager.getRescueTeams()) {
            teams.add(row(team.getTeamId(), team.getMemberNames(), team.getCategories(),
                    team.getSkills(), team.getEquipmentNames(), team.getStatus(),
                    team.getMaxSimultaneousIncidents(), team.getCurrentWorkLoad()));
        }

        List<String> incidents = new ArrayList<>();
        incidents.add("incidentId,animalType,condition,location,animalCount,immediateDanger,"
                + "equipment,reporter,priority,status,teamId,requiredSkills");
        for (RescueIncident incident : manager.getIncidents()) {
            incidents.add(row(incident.getIncidentId(), incident.getAnimal(), incident.getCondition(),
                    incident.getLocation(), incident.getAnimalCount(), incident.isImmediateDanger(),
                    incident.getEquipment(), incident.getReporter(), incident.getLevel(),
                    incident.getStatus(), incident.getTeamId(), incident.getRequiredSkills()));
        }

        writeRows(EQUIPMENTS, items);
        writeRows(TEAMSFILE, teams);
        writeRows(INCIDENTSFILE, incidents);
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

    public void saveReport(List<RescueIncident> incidents) throws IOException {
        List<String> rows = new ArrayList<>();
        rows.add("incidentId,animal,location,teamId,priority,status,group");
        for (RescueIncident incident : incidents) {
            RescueReport report = new RescueReport(incident.getIncidentId(),
                    incident.getAnimal().toString(), incident.getLocation(), incident.getTeamId(),
                    incident.getLevel(), incident.getStatus());
            rows.add(row(report.getIncidentId(), report.getAnimal(), report.getLocation(),
                    report.getTeamId(), report.getLevel(), report.getStatus(), report.getGroup()));
        }
        if (Files.exists(REPORTSFILE)) {
            List<String> old = Files.readAllLines(REPORTSFILE);
            if (!old.isEmpty() && old.get(0).startsWith("generated,")) {
                Files.copy(REPORTSFILE, data.resolve("reports-legacy.csv"));
            }
        }
        writeRows(REPORTSFILE, rows);
    }

    public List<RescueReport> loadReports() throws IOException, InvalidCSVException {
        List<RescueReport> reports = new ArrayList<>();
        String firstBatch = null;
        for (String[] fields : readRows(REPORTSFILE, 7, 8)) {
            int start = 0;
            if (fields.length == 8) {
                if (firstBatch == null) firstBatch = fields[0];
                if (!fields[0].equals(firstBatch)) break;
                start = 1;
            }
            try {
                PriorityLevel level = PriorityLevel.valueOf(fields[start + 4]);
                IncidentStatus status = IncidentStatus.valueOf(fields[start + 5]);
                reports.add(new RescueReport(fields[start], fields[start + 1],
                        fields[start + 2], fields[start + 3], level, status));
            } catch (IllegalArgumentException e) {
                throw new InvalidCSVException("Check report for incident " + fields[start]);
            }
        }
        return reports;
    }



}
