package controller;

import javafx.fxml.FXMLLoader;
import enums.TeamStatus;
import exception.InvalidTeamException;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Equipment;
import model.RescueTeam;
import service.IncidentManager;
import util.FileManager;
import java.io.IOException;
import java.util.*;

public class Controller {

        IncidentManager manager = new IncidentManager();
        FileManager fileManager = new FileManager();

        //Rescue incident screen
//        @FXML private Label activeCount;
//        @FXML private TableColumn<?, ?> animalColumn;
//        @FXML private TextField animalCountInput;
//        @FXML private ComboBox<?> animalTypeInput;
//        @FXML private Button assignTeamButton;
//        @FXML private Label availableCount;
//        @FXML private Button backToQueueButton;
//        @FXML private Button cancelIncidentButton;
//        @FXML private Button clearTeamButton;
//        @FXML private ComboBox<?> conditionInput;
//        @FXML private StackPane contentArea;
//        @FXML private Label criticalCount;
//        @FXML private ComboBox<?> dangerInput;
//        @FXML private Label detailAnimal;
//        @FXML private Label detailAnimalCount;
//        @FXML private Label detailAssignedTeam;
//        @FXML private Label detailDanger;
//        @FXML private Label detailIncidentId;
//        @FXML private Label detailLocation;
//        @FXML private Label detailPriority;
//        @FXML private Label detailReporter;
//        @FXML private Label detailRequirements;
//        @FXML private Label detailScore;
//        @FXML private Button exportReportButton;
//        @FXML private Button findTeamsButton;
//        @FXML private Button generateReportButton;
//        @FXML private VBox incidentDetailView;
//        @FXML private Label incidentFormMessage;
//        @FXML private TableColumn<?, ?> incidentIdColumn;
//        @FXML private VBox incidentQueueView;
//        @FXML private TextField incidentSearch;
//        @FXML private TableColumn<?, ?> incidentStatusColumn;
//        @FXML private ComboBox<?> incidentStatusFilter;
//        @FXML private TableView<?> incidentTable;
//        @FXML private Button incidentsNav;
//        @FXML private TableColumn<?, ?> locationColumn;
//        @FXML private TextField locationInput;
//        @FXML private Label matchingMessage;
//        @FXML private ListView<?> matchingTeamsList;
//        @FXML private Button newIncidentButton;
//        @FXML private VBox newIncidentView;
//        @FXML private Label pendingCount;
//        @FXML private TableColumn<?, ?> priorityColumn;
//        @FXML private ComboBox<?> priorityFilter;
//        @FXML private Button registerTeamButton;
//        @FXML private TableColumn<?, ?> reportAnimalColumn;
//        @FXML private ComboBox<?> reportFilter;
//        @FXML private TableColumn<?, ?> reportIdColumn;
//        @FXML private Label reportMessage;
//        @FXML private TableColumn<?, ?> reportPriorityColumn;
//        @FXML private TableColumn<?, ?> reportStatusColumn;
//        @FXML private ComboBox<?> reportStatusFilter;
//        @FXML private TableView<?> reportTable;
//        @FXML private TableColumn<?, ?> reportTeamColumn;
//        @FXML private TextField reporterContactInput;
//        @FXML private Button reportsNav;
//        @FXML private VBox reportsView;
//        @FXML private TextArea requirementsInput;
//        @FXML private ComboBox<?> riskInput;
//        @FXML private Button saveIncidentButton;
//        @FXML private Button saveStatusButton;
//        @FXML private Button saveTeamButton;
//        @FXML private TextField teamCapacityInput;
//        @FXML private TableColumn<?, ?> teamCategoriesColumn;
//        @FXML private TextField teamCategoriesInput;
//        @FXML private TextField teamEquipmentInput;
//        @FXML private Label teamFormMessage;
//        @FXML private TableColumn<?, ?> teamIdColumn;
//        @FXML private TextField teamIdInput;
//        @FXML private TextField teamMembersInput;
//        @FXML private TableColumn<?, ?> teamSkillsColumn;
//        @FXML private TextField teamSkillsInput;
//        @FXML private TableColumn<?, ?> teamStatusColumn;
//        @FXML private ComboBox<?> teamStatusInput;
//        @FXML private TableView<?> teamTable;
//        @FXML private TableColumn<?, ?> teamWorkloadColumn;
//        @FXML private Button teamsNav;
//        @FXML private VBox teamsView;
//        @FXML private ComboBox<?> updateStatusInput;
//        @FXML private Button viewIncidentButton;

        //Rescue Team Screen
        @FXML private TextField teamCapacityInput;
        @FXML private TableColumn<?, ?> teamCategoriesColumn;
        @FXML private TextField teamEquipmentInput;
        @FXML private Label teamFormMessage;
        @FXML private TableColumn<?, ?> teamIdColumn;
        @FXML private TextField teamIdInput;
        @FXML private TextField teamMembersInput;
        @FXML private TableColumn<?, ?> teamSkillsColumn;
        @FXML private TextField teamSkillsInput;
        @FXML private TableColumn<RescueTeam, ?> teamStatusColumn;
        @FXML private ComboBox<TeamStatus> teamStatusInput;
        @FXML private ComboBox<String> teamAnimalCat;
        @FXML private TableView<?> teamTable;
        @FXML private TableColumn<?, ?> teamWorkloadColumn;
        @FXML private VBox teamsView;

        //Rescue report Screen
//        @FXML private Button generateReportButton;
//        @FXML private TableColumn<?, ?> reportAnimalColumn;
//        @FXML private ComboBox<?> reportFilter;
//        @FXML private TableColumn<?, ?> reportIdColumn;
//        @FXML private Label reportMessage;
//        @FXML private TableColumn<?, ?> reportPriorityColumn;
//        @FXML private TableColumn<?, ?> reportStatusColumn;
//        @FXML private ComboBox<?> reportStatusFilter;
//        @FXML private TableView<?> reportTable;
//        @FXML private TableColumn<?, ?> reportTeamColumn;
//        @FXML private VBox reportsView;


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



        @FXML private void saveTeam()throws InvalidTeamException {

                if(teamIdInput.getText().isEmpty()||
                        teamEquipmentInput.getText().isEmpty()||
                        teamMembersInput.getText().isEmpty()||
                        teamSkillsInput.getText().isEmpty()||
                        teamStatusInput.getValue() == null||
                        teamAnimalCat.getValue() == null){
                        System.out.println("Field can't be empty!");
                }
                try {
                        String id = readTeamId(teamIdInput.getText());
                        String animalCat = teamAnimalCat.getValue();
                        List<String> names = parseLine(teamMembersInput.getText());
                        List<String> skills = parseLine(teamSkillsInput.getText());
                        List<Equipment> equipments = new ArrayList<>();
                        for (String name : parseLine(teamEquipmentInput.getText())){
                                equipments.add(new Equipment(genarateID(equipments),name.trim(),animalCat));
                        }
                        TeamStatus status = teamStatusInput.getValue();
                        RescueTeam rt = new RescueTeam(id,names,animalCat,skills,equipments,status,12);
//                        manager.getRescueTeams().add(rt);
//                        fileManager.assignedTeam(manager);
                }catch (Exception e){}
        }

        @FXML private void clearTeam(){
                teamIdInput.clear();
                teamEquipmentInput.clear();
                teamMembersInput.clear();
                teamSkillsInput.clear();
                teamAnimalCat.getSelectionModel().clearSelection();
                teamStatusInput.getSelectionModel().clearSelection();
        }

        private String readTeamId(String code) {
                        if (code == null || code.length() != 4) {
                                System.out.println("Invalid TeamID");
                                return null;

                        }
                        boolean flagCodeChar = (code.charAt(0) == 'T');

                        boolean flagCodedigit = true;
                        for (int i = 1; i < 4; i++) {
                                if (!Character.isDigit(code.charAt(i))) {
                                        flagCodedigit = false;
                                }
                        }

                        boolean flagCodeExist = false;
                        if (flagCodeChar && flagCodedigit) {
                                for (int j = 0; j < manager.getRescueTeams().size(); j++) {
                                        if (code.equals(manager.getRescueTeams().get(j).getTeamId())) {
                                                flagCodeExist = true;
                                                break;

                                        }
                                }
                        }
                        if (!flagCodeChar) {
                                System.out.println("TeamId invalid");
                                return null;
                        } else if (!flagCodedigit) {
                                System.out.println("TeamId invalid");
                                return null;
                        } else if (flagCodeExist) {
                                System.out.println("TeamId invalid");
                                return null;
                        }
                        return code;
        }

        private String genarateID(List<Equipment> eqs){
                return String.format("E%04d",eqs.size()+1);
        }

        private List<String> parseLine(String input){
                String characters = "[,.:;'\"|]";
                String[] rawFiled = input.split(characters,-1);
                List<String> items = new ArrayList<>();
                for(String field : rawFiled){
                        items.add(field);
                }return items;
        }

        @FXML public void initialize(){
                if(teamAnimalCat != null){
                        String[] animalCategories = {"Bird","Mammal","Reptile"};
                        teamAnimalCat.getItems().addAll(animalCategories);
                }
                if(teamStatusInput != null){
                        teamStatusInput.getItems().setAll(TeamStatus.values());

                }
        }
}
