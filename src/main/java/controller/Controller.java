package controller;

import enums.AnimalCondition;
import enums.IncidentStatus;
import enums.PriorityLevel;
import exception.InvalidCSVException;
import exception.InvalidIncidentException;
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
import javafx.scene.layout.VBox;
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
        @FXML private TableColumn<RescueTeam, String> teamCategoriesColumn;
        @FXML private TextField teamEquipmentInput;
        @FXML private TableColumn<RescueTeam, String> teamIdColumn;
        @FXML private TextField teamMembersInput;
        @FXML private TableColumn<RescueTeam, List<String>> teamSkillsColumn;
        @FXML private TextField teamSkillsInput;
        @FXML private TextField currentWorkload;
        @FXML private TableColumn<RescueTeam, TeamStatus> teamStatusColumn;
        @FXML private ComboBox<TeamStatus> teamStatusInput;
        @FXML private ComboBox<String> teamAnimalCat;
        @FXML private TableView<RescueTeam> teamTable;
        @FXML private TableColumn<RescueTeam, Integer> teamWorkloadColumn;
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
