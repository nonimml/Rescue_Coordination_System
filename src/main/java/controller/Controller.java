package controller;

import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import exception.InvalidIncidentException;
import javafx.fxml.FXMLLoader;
import enums.TeamStatus;
import exception.InvalidTeamException;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.*;
import service.IncidentManager;
import service.PriorityCalculator;
import util.FileManager;
import java.io.IOException;
import java.util.*;

public class Controller {

        IncidentManager manager = new IncidentManager();
        FileManager fileManager = new FileManager();

        //Rescue incident screen
        @FXML private TableColumn<?, ?> animalColumn;
        @FXML private TextField incidentSearch;
        @FXML private ComboBox<?> priorityFilter;
        @FXML private TableView<?> incidentTable;
        @FXML private ComboBox<?> incidentStatusFilter;
        @FXML private TableColumn<?, ?> incidentIdColumn;
        @FXML private TableColumn<?, ?> locationColumn;
        @FXML private TableColumn<?, ?> priorityColumn;
        @FXML private TableColumn<?, ?> incidentStatusColumn;

        //Rescue Team Screen
        @FXML private TextField teamCapacityInput;
        @FXML private TableColumn<RescueTeam, ?> teamCategoriesColumn;
        @FXML private TextField teamEquipmentInput;
        @FXML private TableColumn<RescueTeam, ?> teamIdColumn;
        @FXML private TextField teamMembersInput;
        @FXML private TableColumn<RescueTeam, ?> teamSkillsColumn;
        @FXML private TextField teamSkillsInput;
        @FXML private TableColumn<RescueTeam, ?> teamStatusColumn;
        @FXML private ComboBox<TeamStatus> teamStatusInput;
        @FXML private ComboBox<String> teamAnimalCat;
        @FXML private TableView<?> teamTable;
        @FXML private TableColumn<RescueTeam, ?> teamWorkloadColumn;
        //@FXML private VBox teamsView;

        //Rescue report Screen
        @FXML private Button generateReportButton;
        @FXML private TableColumn<?, ?> reportAnimalColumn;
        @FXML private ComboBox<?> reportFilter;
        @FXML private TableColumn<?, ?> reportIdColumn;
        @FXML private TableColumn<?, ?> reportPriorityColumn;
        @FXML private TableColumn<?, ?> reportStatusColumn;
        @FXML private ComboBox<?> reportStatusFilter;
        @FXML private TableView<?> reportTable;
        @FXML private TableColumn<?, ?> reportTeamColumn;
        @FXML private VBox reportsView;

        //report Incident Screen
        @FXML private TextField animalCountInput;
        @FXML private ComboBox<String> animalTypeInput;
        @FXML private ComboBox<AnimalCondition> conditionInput;
        @FXML private ComboBox<String> dangerInput;
        @FXML private TextField incidentIdInput;
        @FXML private TextField locationInput;
        @FXML private TextField reporterContactInput;
        @FXML private TextField reporterNameInput;
        @FXML private ComboBox<IncidentStatus> incidentStatus;
        @FXML private ComboBox<String> selectTeam;
        @FXML private ComboBox<String> selectEquipments;


        @FXML
        private void ViewRescueTeams() throws IOException {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/view/rescueTeams.fxml")
                );

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load(), 1150, 625));
                stage.show();
        }

        @FXML
        private void ViewRescueReports() throws IOException {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/view/reports.fxml")
                );

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load(), 1150, 625));
                stage.show();
        }

        @FXML
        private void reportNewIncident() throws IOException {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/view/reportIncident.fxml")
                );

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load(), 1150, 625));
                stage.show();
        }

        @FXML private void report()throws InvalidIncidentException,IOException{
                if(animalCountInput.getText().isEmpty()||animalTypeInput.getValue() == null||conditionInput.getValue() == null||
                        dangerInput.getValue() == null||selectEquipments.getValue() == null||
                        locationInput.getText().isEmpty()||reporterContactInput.getText().isEmpty()||reporterNameInput.getText().isEmpty()
                ){
                        System.out.println("Field Can't be empty");
                        return;
                }
                try {
                        String id = generateIncidentId();
                        AnimalCondition condition = conditionInput.getValue();
                        Animal animal = switch (animalTypeInput.getValue()) {
                                case "Bird"    -> new Bird(condition);
                                case "Mammal"  -> new Mammal(condition);
                                case "Reptile" -> new Reptile(condition);
                                default -> throw new IllegalArgumentException("Unknown animal");
                        };
                        String location = locationInput.getText();
                        int animalCount = readInt(animalCountInput.getText());
                        boolean isDangered = (dangerInput.getValue().equalsIgnoreCase("Yes")) ? true : false;
                        String equipments = selectEquipments.getValue();
                        String reporter = reporterNameInput.getText();
                        int contact = readContact(reporterContactInput.getText());
                        IncidentStatus status = incidentStatus.getValue();
                        PriorityCalculator calculator = new PriorityCalculator();
                        int score = calculator.calculatePriority(condition, isDangered, animalCount);
                        PriorityLevel level = calculator.classifyPriority(score);
                        Reporter reporterDetails = new Reporter(reporter,contact);
                        RescueIncident incident = new RescueIncident(
                                id,animal,condition,location,animalCount,isDangered,equipments,reporterDetails,level,status
                        );
                        manager.reportIncident(incident);
                        fileManager.writeIncident(manager);
                        Stage stage = (Stage) locationInput.getScene().getWindow();
                        stage.close();

                }catch (InvalidIncidentException e){} catch (InvalidCSVException e) {
                    throw new RuntimeException(e);
                }
        }

        @FXML private void cancelReport() {
                conditionInput.getItems().clear();
                animalTypeInput.getItems().clear();
                locationInput.clear();
                animalCountInput.clear();
                dangerInput.getItems().clear();
                selectEquipments.getItems().clear();
                reporterNameInput.clear();
                reporterContactInput.clear();
                Stage stage = (Stage) locationInput.getScene().getWindow();
                stage.close();
        }



        @FXML private void saveTeam()throws InvalidTeamException {

                if(teamEquipmentInput.getText().isEmpty()||
                        teamMembersInput.getText().isEmpty()||
                        teamSkillsInput.getText().isEmpty()||
                        teamStatusInput.getValue() == null||
                        teamAnimalCat.getValue() == null){
                        System.out.println("Field can't be empty!");
                }
                try {
                        
                        String animalCat = teamAnimalCat.getValue();
                        String id = generateTeamId(animalCat);
                        List<String> names = parseLine(teamMembersInput.getText());
                        List<String> skills = parseLine(teamSkillsInput.getText());
                        List<Equipment> equipments = new ArrayList<>();
                        for (String name : parseLine(teamEquipmentInput.getText())) {
                                String equipmentId = generateID(manager.getEquipments());
                                Equipment equipment = new Equipment(equipmentId, name.trim(), animalCat);

                                equipments.add(equipment);
                                manager.getEquipments().add(equipment);
                        }
                        TeamStatus status = teamStatusInput.getValue();
                        RescueTeam rt = new RescueTeam(id,names,animalCat,skills,equipments,status,12);
                        manager.getRescueTeams().add(rt);
                        fileManager.saveRescueTeams(manager);
                        System.out.println("Team saved");
                }catch (Exception e){
                        System.out.println("Failed!");
                }
        }

        @FXML private void clearTeam(){
                teamEquipmentInput.clear();
                teamMembersInput.clear();
                teamSkillsInput.clear();
                teamAnimalCat.getSelectionModel().clearSelection();
                teamStatusInput.getSelectionModel().clearSelection();
        }

        private String generateTeamId(String category) {
                if(category.equalsIgnoreCase("Bird")) return String.format("B%03d",manager.getRescueTeams().size()+1);
                else if (category.equalsIgnoreCase("Mammal") )return String.format("M%03d",manager.getRescueTeams().size()+1);
                else return String.format("R%03d",manager.getRescueTeams().size()+1);
        }

        private String generateID(List<Equipment> eqs){
                return String.format("E%04d",eqs.size()+1);
        }

        private String generateIncidentId(){
                return String.format("INC%04d",manager.getIncidents().size()+1);
        }

        private List<String> parseLine(String input){
                String characters = "[,.:;'\"|]";
                String[] rawFiled = input.split(characters,-1);
                List<String> items = new ArrayList<>();
                for(String field : rawFiled){
                        items.add(field);
                }return items;
        }

        private Integer readInt(String value){
                try {
                        int Number = Integer.parseInt(value);
                        if(!(Number < 0)){
                                return Number;
                        }
                        System.out.println("Enter Number");
                } catch (Exception e) {
                        System.out.println("Enter a numerical value not a String");
                }
                return 0;
        }

        private Integer readContact(String value){
                try {
                    int contactNumber = Integer.parseInt(value);
                    if(value.length() == 10){
                            return contactNumber;
                    }
                    System.out.println("Contact Invalid");
                }catch (Exception e){
                        System.out.println("Contact not valid! example : 0706510392");
                }
                return 0;
        }

        @FXML public void initialize(){
                String[] animalCategories = {"Bird","Mammal","Reptile"};
                if(teamAnimalCat != null && teamStatusInput != null){
                        teamAnimalCat.getItems().addAll(animalCategories);
                        teamStatusInput.getItems().setAll(TeamStatus.values());

                }
                if (incidentIdInput != null) {
                        incidentIdInput.setText(generateIncidentId());
                        incidentIdInput.setDisable(true);
                }

                if (animalTypeInput != null) {
                        animalTypeInput.getItems().setAll(animalCategories);
                }

                if (conditionInput != null) {
                        conditionInput.getItems().setAll(AnimalCondition.values());
                }

                if (dangerInput != null) {
                        dangerInput.getItems().setAll("Yes", "No");
                }

                if (incidentStatus != null) {
                        incidentStatus.getItems().setAll(IncidentStatus.values());
                }
                if (selectEquipments != null) {
                        try {
                                for (Equipment equipment : fileManager.loadEquipments()) {
                                        selectEquipments.getItems().add(equipment.getEquipmentName());
                                }
                        } catch (IOException e) {
                        }
                }
        }
}
