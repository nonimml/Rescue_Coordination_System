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
import javafx.stage.Modality;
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
        private void report() {
                try {
                        RescueIncident incident = readIncidentForm();
                        RescueTeam team = selectTeam.getValue();
                        manager.reportIncident(incident);
                        if (team != null) {
                                try {
                                        new RescueCoordinator(manager).assignTeam(incident, team.getTeamId());
                                } catch (RuntimeException e) {
                                        manager.getIncidents().remove(incident);
                                        throw e;
                                }
                        }
                        newIncident = incident;
                        result = incident.getIncidentId() + " saved · " + incident.getStatus();
                        cancelReport();
                } catch (RuntimeException e) {
                        Controller.showAlert(e.getMessage());
                }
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
        private void reportNewIncident() throws IOException {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/view/reportIncident.fxml")
                );

                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load(), 1150, 625));
                stage.show();
        }


        @FXML private void cancelReport() {
                Stage stage = (Stage) locationInput.getScene().getWindow();
                stage.close();
        }



        @FXML private void saveTeam(){
                try {
                        List<String> members = IncidentManager.splitValues(teamMembersInput.getText());
                        List<String> skills = IncidentManager.splitValues(teamSkillsInput.getText());
                        List<String> categories = IncidentManager.splitValues(teamAnimalCat.getText());
                        if (members.isEmpty() || categories.isEmpty()) {
                                throw new InvalidTeamException("Enter team members and animal categories.");
                        }
                        for (String type : categories) {
                                if (!type.matches("(?i)Bird|Mammal|Reptile")) {
                                        throw new InvalidTeamException("Use Bird, Mammal or Reptile.");
                                }
                        }
                        int capacity = readInt(teamCapacityInput, "maximum incidents");
                        int workload = readInt(currentWorkload, "current workload");
                        if (capacity < 1 || workload < 0 || workload > capacity) {
                                throw new InvalidTeamException("Capacity must be positive. Workload must be between 0 and capacity.");
                        }
                        if (editing != null && workload < manager.activeCount(editing)) {
                                throw new InvalidTeamException("Workload must cover all active assignments.");
                        }
                        TeamStatus status = teamStatusInput.getValue();
                        if (status == TeamStatus.ASSIGNED && workload == 0) {
                                throw new InvalidTeamException("An assigned team needs at least one active incident.");
                        }
                        if (status == TeamStatus.AVAILABLE && workload > 0) status = TeamStatus.ASSIGNED;
                        String category = String.join("; ", categories);
                        String id = manager.generateTeamId(category.toUpperCase(Locale.ROOT));
                        if (editing != null) id = editing.getTeamId();
                        List<Equipment> items = manager.equipmentFor(teamEquipmentInput.getText(), category, String.join("; ", skills));
                        RescueTeam team = new RescueTeam(id, members, category, skills, items, status, capacity, workload);
                        if (editing == null) {
                                manager.addTeam(team);
                        } else {
                                int index = manager.getRescueTeams().indexOf(editing);
                                manager.getRescueTeams().set(index, team);
                                for (RescueIncident incident : manager.getIncidents()) {
                                        if (incident.getAssignedTeam() == editing) incident.assignedTeam(team);
                                }
                        }
                        result = id + " saved";
                        cancelReport();
                } catch (RuntimeException e) {
                        Controller.showAlert(e.getMessage());
                }
        }
        public RescueIncident getNewIncident() {
                return newIncident;
        }

        public boolean isSaved() {
                return result != null;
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

        private void showSuitableTeams() {
                RescueIncident incident = incidentTable.getSelectionModel().getSelectedItem();
                selectTeam.setValue(null);
                selectTeam.getItems().clear();
                incidentStatus.setValue(null);
                incidentStatus.getItems().clear();
                incidentDetails.setText("Select an incident to see its details.");
                selectTeam.setPromptText("No assignment needed");
                if (incident != null) {
                        incidentDetails.setText(incident.getIncidentId() + "   •   Animals: " + incident.getAnimalCount()
                                + "   •   Danger: " + incident.isImmediateDanger() + "   •   High risk: " + incident.isHighRisk()
                                + "   •   Equipment: " + display(incident.getEquipment())
                                + "   •   Skills: " + display(incident.getRequiredSkills())
                                + "   •   Reporter: " + incident.getReporter());
                        if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                                selectTeam.getItems().setAll(coordinator.findSuitableTeams(incident));
                                selectTeam.setPromptText("No suitable team available");
                                selectTeam.getSelectionModel().selectFirst();
                                incidentStatus.getItems().add(IncidentStatus.CANCELLED);
                        } else if (incident.isActive()) {
                                if (incident.getStatus() == IncidentStatus.ASSIGNED) {
                                        incidentStatus.getItems().add(IncidentStatus.IN_PROGRESS);
                                }
                                incidentStatus.getItems().addAll(IncidentStatus.COMPLETED, IncidentStatus.CANCELLED);
                        }
                }
                selectTeam.setDisable(selectTeam.getItems().isEmpty());
                assignButton.setDisable(selectTeam.getItems().isEmpty());
                incidentStatus.setDisable(incidentStatus.getItems().isEmpty());
                updateButton.setDisable(incidentStatus.getItems().isEmpty());
        }

        private String display(String value) {
                if (value.isBlank()) return "None";
                return value;
        }

        @FXML
        private void assignSelectedTeam() {
                RescueIncident incident = incidentTable.getSelectionModel().getSelectedItem();
                RescueTeam team = selectTeam.getValue();
                if (team == null || incident == null) return;
                try {
                        coordinator.assignTeam(incident, team.getTeamId());
                        saveChanges(team.getTeamId() + " assigned to " + incident.getIncidentId());
                } catch (RuntimeException e) {
                        showAlert(e.getMessage());
                }
        }

        @FXML
        private void updateStatus() {
                RescueIncident incident = incidentTable.getSelectionModel().getSelectedItem();
                if (incident == null || incidentStatus.getValue() == null) {
                        showAlert("Select an incident and a new status.");
                        return;
                }
                try {
                        coordinator.updateStatus(incident, incidentStatus.getValue());
                        saveChanges(incident.getIncidentId() + " updated");
                } catch (RuntimeException e) {
                        showAlert(e.getMessage());
                }
        }

        private void saveChanges(String success) {
                try {
                        fileManager.saveData(manager);
                        refresh();
                        message.setText(success);
                } catch (IOException e) {
                        reload();
                        showAlert("Could not save changes. " + e.getMessage());
                }
        }

        @FXML
        private void displayTeams() {
                if (manager == null) return;
                List<RescueTeam> rows = new ArrayList<>();
                int free = 0;
                for (RescueTeam team : manager.getRescueTeams()) {
                        if (team.getStatus() != TeamStatus.UNAVAILABLE) free += team.getFreeSlots();
                        if (teamFilter.getSelectionModel().getSelectedIndex() <= 0
                                || team.getStatus().name().equals(teamFilter.getValue())) {
                                rows.add(team);
                        }
                }
                teamTable.setItems(FXCollections.observableArrayList(rows));
                teamSummary.setText(manager.getRescueTeams().size() + " registered     •     " + free + " free slots");
        }

        @FXML
        private void editTeam() {
                RescueTeam team = teamTable.getSelectionModel().getSelectedItem();
                if (team == null) {
                        showAlert("Select a rescue team first.");
                        return;
                }
                openForm("rescueTeams", "Edit team", team);
        }

        private void openForm(String name, String title, RescueTeam team) {
                try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + name + ".fxml"));
                        Scene scene = new Scene(loader.load());
                        scene.getStylesheets().addAll(workspace.getScene().getStylesheets());
                        FormController form = loader.getController();
                        form.prepare(manager, team, title);
                        Stage stage = new Stage();
                        stage.initOwner(workspace.getScene().getWindow());
                        stage.initModality(Modality.WINDOW_MODAL);
                        stage.setTitle(title);
                        stage.setScene(scene);
                        stage.showAndWait();
                        if (form.isSaved()) {
                                incidentSearch.clear();
                                priorityFilter.getSelectionModel().selectFirst();
                                incidentStatusFilter.getSelectionModel().selectFirst();
                                teamFilter.getSelectionModel().selectFirst();
                                if (form.getNewIncident() != null && incidentTable.getItems().contains(form.getNewIncident())) {
                                        incidentTable.getSelectionModel().select(form.getNewIncident());
                                        incidentTable.scrollTo(form.getNewIncident());
                                }
                        }
                } catch (Exception e) {
                        showAlert(e.getMessage());
                }
        }

        @FXML
        private void generateReport() {
                try {
                        fileManager.saveReport(manager.getIncidents());
                        message.setText("Report saved to data/reports.csv");
                        loadReports();
                } catch (Exception e) {
                        showAlert(e.getMessage());
                }
        }

        private void loadReports() {
                try {
                        reports = fileManager.loadReports();
                        reportFilter.getItems().clear();
                        for (RescueReport row : reports) {
                                if (!reportFilter.getItems().contains(row.getGenerated())) {
                                        reportFilter.getItems().add(row.getGenerated());
                                }
                        }
                        reportStatusFilter.getSelectionModel().selectFirst();
                        reportFilter.getSelectionModel().selectFirst();
                        displayReports();
                } catch (Exception e) {
                        reports.clear();
                        reportFilter.getItems().clear();
                        displayReports();
                        message.setText("Cannot load reports. " + e.getMessage());
                }
        }

        @FXML
        private void displayReports() {
                List<RescueReport> rows = new ArrayList<>();
                int completed = 0;
                int pending = 0;
                int cancelled = 0;
                for (RescueReport report : reports) {
                        if (!report.getGenerated().equals(reportFilter.getValue())) continue;
                        if (report.getGroup().equals("Completed")) completed++;
                        else if (report.getGroup().equals("Pending")) pending++;
                        else cancelled++;
                        if (reportStatusFilter.getSelectionModel().getSelectedIndex() <= 0
                                || report.getGroup().equals(reportStatusFilter.getValue())) {
                                rows.add(report);
                        }
                }
                reportSummary.setText(completed + " completed     •     " + pending + " pending     •     " + cancelled + " cancelled");
                reportTable.setItems(FXCollections.observableArrayList(rows));
        }





        @FXML
        private void reload() {
                try {
                        manager = fileManager.loadStartupData();
                        coordinator = new RescueCoordinator(manager);
                        workspace.setDisable(false);
                        message.setText("Data loaded");
                        for (RescueTeam team : manager.getRescueTeams()) {
                                if (team.getMaxSimultaneousIncidents() == 0) {
                                        message.setText("Teams with zero capacity cannot receive assignments. Edit them in Rescue teams.");
                                        break;
                                }
                        }
                        refresh();
                        loadReports();
                } catch (Exception e) {
                        workspace.setDisable(true);
                        message.setText("Check the data files, then click Reload. " + e.getMessage());
                }
        }

        private void refresh() {
                displayIncidents();
                displayTeams();
        }

        @FXML
        private void displayIncidents() {
                if (manager == null) return;
                List<RescueIncident> rows = new ArrayList<>();
                String search = incidentSearch.getText().trim().toLowerCase(Locale.ROOT);
                int pending = 0;
                int critical = 0;
                for (PriorityLevel level : PriorityLevel.values()) {
                        for (RescueIncident incident : manager.getIncidents()) {
                                if (incident.getLevel() != level) continue;
                                if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                                        pending++;
                                        if (level == PriorityLevel.CRITICAL) critical++;
                                }
                                String text = incident.getIncidentId() + " " + incident.getAnimal() + " "
                                        + incident.getLocation() + " " + incident.getTeamId();
                                if (!text.toLowerCase(Locale.ROOT).contains(search)) continue;
                                if (priorityFilter.getSelectionModel().getSelectedIndex() > 0
                                        && !level.name().equals(priorityFilter.getValue())) continue;
                                if (incidentStatusFilter.getSelectionModel().getSelectedIndex() > 0
                                        && !incident.getStatus().name().equals(incidentStatusFilter.getValue())) continue;
                                rows.add(incident);
                        }
                }
                incidentSummary.setText(pending + " awaiting assignment     •     " + critical + " critical pending");
                RescueIncident selected = incidentTable.getSelectionModel().getSelectedItem();
                incidentTable.setItems(FXCollections.observableArrayList(rows));
                if (rows.contains(selected)) incidentTable.getSelectionModel().select(selected);
                else incidentTable.getSelectionModel().selectFirst();
                showSuitableTeams();
        }

        public static void showAlert(String message) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setHeaderText("WildCare");
                alert.setContentText(message);
                alert.showAndWait();
        }

}
