package util;
import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import java.io.*;
import java.util.Scanner;

public class FileManager {
    private File INCIDENTSFILE = new File("data/incidents.csv");
    private File TEAMSFILE = new File("data/teams.csv");
    private File REPORTSFILE = new File("data/reports");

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



}
