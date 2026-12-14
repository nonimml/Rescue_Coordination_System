package controller;

import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import exception.InvalidIncidentException;
import exception.MissingLocationException;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import enums.TeamStatus;
import exception.InvalidTeamException;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.*;
import service.IncidentManager;
import service.PriorityCalculator;
import util.FileManager;
import java.io.IOException;
import java.util.*;

public class Controller {
        private final ObservableList<RescueTeam> teamObservableList = FXCollections.observableArrayList();
        private final IncidentManager manager = new IncidentManager();
        private final FileManager fileManager = new FileManager();
        private final RescueCoordinator coordinator = new RescueCoordinator(manager);

        @FXML private Label titleLabel;
        @FXML private TextField incidentIdInput;
        @FXML private ComboBox<String> animalTypeInput;
        @FXML private ComboBox<AnimalCondition> conditionInput;
        @FXML private TextField locationInput;
        @FXML private TextField animalCountInput;
        @FXML private ComboBox<String> dangerInput;
        @FXML private CheckBox highRiskInput;
        @FXML private ComboBox<String> selectEquipments;
        @FXML private TextField requiredSkills;
        @FXML private TextField reporterNameInput;
        @FXML private TextField reporterContactInput;
        @FXML private TextField teamMembersInput;
        @FXML private TextField teamAnimalCat;
        @FXML private TextField teamSkillsInput;
        @FXML private TextField teamEquipmentInput;
        @FXML private ComboBox<TeamStatus> teamStatusInput;
        @FXML private TextField teamCapacityInput;
        @FXML private TextField currentWorkload;
        @FXML private TabPane workspace;
        @FXML private Label message;
        @FXML private Label incidentSummary;
        @FXML private Label teamSummary;
        @FXML private Label reportSummary;
        @FXML private Label incidentDetails;
        @FXML private TableView<RescueIncident> incidentTable;
        @FXML private TableView<RescueTeam> teamTable;
        @FXML private TableView<RescueIncident> reportTable;
        @FXML private TextField incidentSearch;
        @FXML private ComboBox<String> priorityFilter;
        @FXML private ComboBox<String> incidentStatusFilter;
        @FXML private ComboBox<String> teamFilter;
        @FXML private ComboBox<String> reportFilter;
        @FXML private ComboBox<String> reportStatusFilter;
        @FXML private ComboBox<RescueTeam> selectTeam;
        @FXML private ComboBox<IncidentStatus> incidentStatus;
        @FXML private Button assignButton;
        @FXML private Button updateButton;

        @FXML
        public void initialize() {
                setupTable(incidentTable, "incidentId", "animal", "condition", "location", "score", "level", "status", "teamId");
                setupTable(teamTable, "teamId", "memberNames", "categories", "skills", "equipmentNames", "status", "load");
                setupTable(reportTable, "incidentId", "animal", "location", "level", "teamId", "status", "group");

                priorityFilter.getItems().add("All priorities");
                for (PriorityLevel level : PriorityLevel.values()) priorityFilter.getItems().add(level.name());
                incidentStatusFilter.getItems().add("All statuses");
                for (IncidentStatus status : IncidentStatus.values()) incidentStatusFilter.getItems().add(status.name());
                teamFilter.getItems().add("All teams");
                for (TeamStatus status : TeamStatus.values()) teamFilter.getItems().add(status.name());
                reportStatusFilter.getItems().addAll("All incidents", "Pending", "Completed", "Cancelled");
                priorityFilter.getSelectionModel().selectFirst();
                incidentStatusFilter.getSelectionModel().selectFirst();
                teamFilter.getSelectionModel().selectFirst();
                reportStatusFilter.getSelectionModel().selectFirst();
                incidentTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<RescueIncident>() {
                        @Override
                        public void changed(ObservableValue<? extends RescueIncident> value,
                                            RescueIncident previous, RescueIncident current) {
                                showSuitableTeams();
                        }
                });
                reload();
        }

        public void prepare(IncidentManager manager, RescueTeam team, String title) {
                this.manager = manager;
                editing = team;
                titleLabel.setText(title);
                if (incidentIdInput != null) {
                        incidentIdInput.setText(manager.generateIncidentId());
                        animalTypeInput.getItems().setAll("Bird", "Mammal", "Reptile");
                        conditionInput.getItems().setAll(AnimalCondition.values());
                        dangerInput.getItems().setAll("Yes", "No");
                        for (Equipment item : manager.getEquipments()) {
                                String name = item.getEquipmentName();
                                if (!selectEquipments.getItems().contains(name)) selectEquipments.getItems().add(name);
                        }
                        return;
                }
                teamStatusInput.getItems().setAll(TeamStatus.values());
                teamStatusInput.setValue(TeamStatus.AVAILABLE);
                currentWorkload.setText("0");
                if (team != null) {
                        titleLabel.setText(title + " " + team.getTeamId());
                        teamMembersInput.setText(team.getMemberNames());
                        teamAnimalCat.setText(team.getCategories());
                        teamSkillsInput.setText(team.getSkills());
                        teamEquipmentInput.setText(team.getEquipmentNames());
                        teamStatusInput.setValue(team.getStatus());
                        teamCapacityInput.setText(String.valueOf(team.getMaxSimultaneousIncidents()));
                        currentWorkload.setText(String.valueOf(team.getCurrentWorkLoad()));
                }
        }

        private RescueIncident readIncidentForm() {
                AnimalCondition condition = conditionInput.getValue();
                if (animalTypeInput.getValue() == null || condition == null || dangerInput.getValue() == null) {
                        throw new InvalidIncidentException("Select an animal, condition and immediate danger.");
                }
                Animal animal = Animal.create(animalTypeInput.getValue(), condition);
                String location = locationInput.getText().trim();
                if (location.isEmpty()) throw new MissingLocationException("Enter the incident location.");
                int count = readInt(animalCountInput, "number of animals");
                boolean danger = "Yes".equals(dangerInput.getValue());
                String equipment = selectEquipments.getEditor().getText().trim();
                Reporter reporter = new Reporter(reporterNameInput.getText().trim(), reporterContactInput.getText().trim());
                RescueIncident incident = new RescueIncident(incidentIdInput.getText(), animal, condition,
                        location, count, danger, equipment, reporter, null, IncidentStatus.PENDING_ASSIGNMENT);
                incident.setRequiredSkills(requiredSkills.getText().trim());
                incident.setHighRisk(highRiskInput.isSelected());
                new PriorityCalculator().assess(incident);
                return incident;
        }

        @FXML
        private void findTeams() {
                selectTeam.setValue(null);
                selectTeam.getItems().clear();
                try {
                        RescueIncident incident = readIncidentForm();
                        RescueCoordinator coordinator = new RescueCoordinator(manager);
                        selectTeam.getItems().setAll(coordinator.findSuitableTeams(incident));
                        if (selectTeam.getItems().isEmpty()) selectTeam.setPromptText("No match · save as pending");
                        else selectTeam.setPromptText("Select a team or leave pending");
                } catch (RuntimeException e) {
                        Controller.showAlert(e.getMessage());
                }
        }

        private <T> void setupTable(TableView<T> table, String... fields) {
                for (int i = 0; i < fields.length; i++) {
                        TableColumn<T, ?> column = table.getColumns().get(i);
                        column.setCellValueFactory(new PropertyValueFactory<>(fields[i]));
                        column.setSortable(false);
                }
                table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        }


        @FXML
        private void ViewRescueTeams() throws IOException{

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/view/rescueTeams.fxml")
                );

                Stage stage = new Stage();
                loadTeams();
                stage.setScene(new Scene(loader.load(), 1150, 625));
                stage.show();
        }

        @FXML
        private void ViewRescueReports() throws IOException, InvalidCSVException {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/view/reports.fxml")
                );

                Stage stage = new Stage();
                Controller controller = new Controller();
                //controller.loadStartupData();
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
                        currentWorkload.getText().isEmpty()||
                        teamStatusInput.getValue() == null||
                        teamAnimalCat.getValue() == null){
                        System.out.println("Field can't be empty!");
                }
                try {
                        
                        String animalCat = teamAnimalCat.getValue();
                        String id = manager.generateTeamId(manager,animalCat);
                        List<String> names = parseLine(teamMembersInput.getText());
                        List<String> skills = parseLine(teamSkillsInput.getText());
                        List<Equipment> equipments = new ArrayList<>();
                        String equipmentType = String.join("; ", skills);
                        for (String name : parseLine(teamEquipmentInput.getText())) {
                                String equipmentId = manager.generateID(manager.getEquipments());
                                Equipment equipment = new Equipment(equipmentId, name.trim(), animalCat, equipmentType);

                                equipments.add(equipment);
                                manager.addEquipents(equipment);
                        }
                        TeamStatus status = teamStatusInput.getValue();
                        int workload = readInt(currentWorkload.getText());
                        RescueTeam rt = new RescueTeam(id,names,animalCat,skills,equipments,status,workload);
                        manager.getRescueTeams().add(rt);
                        fileManager.saveRescueTeams(manager);
                        System.out.println("Team saved");
                }catch (Exception e){
                        System.out.println("Failed! ");
                }
        }

        @FXML private void clearTeam(){
                teamEquipmentInput.clear();
                teamMembersInput.clear();
                teamSkillsInput.clear();
                teamAnimalCat.getSelectionModel().clearSelection();
                teamStatusInput.getSelectionModel().clearSelection();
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

        private void showSuitableTeams(RescueIncident incident) {
                RescueIncident selectedIncident = incident;
                selectTeam.setValue(null);
                selectTeam.getItems().clear();

                for (RescueTeam team : coordinator.findSuitableTeams(incident)) {
                        selectTeam.getItems().add(team.getTeamId());
                }
                boolean empty = selectTeam.getItems().isEmpty();
                if (!empty) {
                        selectTeam.getSelectionModel().selectFirst();
                }
        }


        public void loadTeams(){
                teamIdColumn.setCellValueFactory(new PropertyValueFactory<>("teamId"));
                teamSkillsColumn.setCellValueFactory(new PropertyValueFactory<>("rescueSkills"));
                teamStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
                teamWorkloadColumn.setCellValueFactory(new PropertyValueFactory<>("currentWorkLoad"));
                teamCategoriesColumn.setCellValueFactory(new PropertyValueFactory<>("Categories"));
                teamTable.setItems(teamObservableList);
        }



        public  void loadStartupData() throws IOException, InvalidCSVException {
                new FileManager().loadTeams(manager);
        }

}
