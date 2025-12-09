package ginf.atelierjdbcjavafx.controller;

import ginf.atelierjdbcjavafx.MainApp;
import ginf.atelierjdbcjavafx.dao.FormationDAO;
import ginf.atelierjdbcjavafx.dao.StudentDAO;
import ginf.atelierjdbcjavafx.model.Formation;
import ginf.atelierjdbcjavafx.model.Student;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class MainController {

    // UI
    @FXML
    private ComboBox<Formation> cbFormation;

    @FXML
    private TableView<Student> tableStudents;

    @FXML
    private TableColumn<Student, String> colId;

    @FXML
    private TableColumn<Student, String> colName;

    @FXML
    private TableColumn<Student, Double> colMoyenne;

    @FXML
    private Label lblMoyenneFormation;

    // DAO
    private FormationDAO formationDAO = new FormationDAO();
    private StudentDAO studentDAO = new StudentDAO();

    private ObservableList<Student> studentList = FXCollections.observableArrayList();

    // INITIALISATION ----------------------------------------------------------
    @FXML
    public void initialize() {

        // Config colonnes
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colMoyenne.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(data.getValue().getMoyenne()).asObject());

        tableStudents.setItems(studentList);

        // Charger les formations
        try {
            List<Formation> formations = formationDAO.getAll();
            cbFormation.setItems(FXCollections.observableArrayList(formations));
        } catch (SQLException e) {
            showError("Erreur BD", e.getMessage());
        }

        // Quand on choisit une formation → charger les étudiants
        cbFormation.setOnAction(event -> loadStudentsForSelectedFormation());
    }

    // CHARGEMENT DES ÉTUDIANTS ------------------------------------------------
    private void loadStudentsForSelectedFormation() {
        Formation f = cbFormation.getSelectionModel().getSelectedItem();
        if (f == null) return;

        try {
            List<Student> list = studentDAO.findByFormation(f.getId());
            studentList.setAll(list);
            updateMoyenneFormation();
        } catch (SQLException e) {
            showError("Erreur BD", e.getMessage());
        }
    }

    private void updateMoyenneFormation() {
        if (studentList.isEmpty()) {
            lblMoyenneFormation.setText("N/A");
            return;
        }
        double sum = studentList.stream().mapToDouble(Student::getMoyenne).sum();
        double avg = sum / studentList.size();
        lblMoyenneFormation.setText(String.format("%.2f", avg));
    }

    // AJOUT D'ÉTUDIANT --------------------------------------------------------
    @FXML
    private void onAddStudent() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/ginf/atelierjdbcjavafx/add-student-view.fxml")
            );

            Parent root = loader.load();
            AddStudentController controller = loader.getController();

            // Passer le DAO
            controller.setStudentDAO(studentDAO);

            // Option : présélectionner la formation du combo principal
            Formation f = cbFormation.getSelectionModel().getSelectedItem();
            controller.setInitialFormation(f);

            openDialog(root, "Ajouter un étudiant");

            // Recharger
            loadStudentsForSelectedFormation();

        } catch (IOException e) {
            showError("Erreur", "Impossible d'ouvrir l'écran d'ajout : " + e.getMessage());
        }
    }

    // MODIFICATION ------------------------------------------------------------
    @FXML
    private void onEditStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Aucun étudiant sélectionné", "Veuillez en choisir un dans le tableau.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/ginf/atelierjdbcjavafx/add-student-view.fxml")
            );

            Parent root = loader.load();
            AddStudentController controller = loader.getController();

            controller.setStudentDAO(studentDAO);

            // Formation sélectionnée dans le combo principal
            Formation f = cbFormation.getSelectionModel().getSelectedItem();

            controller.setEditStudent(selected, f);

            openDialog(root, "Modifier un étudiant");

            loadStudentsForSelectedFormation();

        } catch (IOException e) {
            showError("Erreur", "Impossible d'ouvrir l'écran de modification : " + e.getMessage());
        }
    }

    // SUPPRESSION --------------------------------------------------------------
    @FXML
    private void onDeleteStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection requise", "Veuillez sélectionner un étudiant à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer l'étudiant");
        confirm.setHeaderText(null);
        confirm.setContentText("Voulez-vous vraiment supprimer : " + selected.getName() + " ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    studentDAO.delete(selected.getId());
                    loadStudentsForSelectedFormation();
                } catch (Exception e) {
                    showError("Erreur", "Impossible de supprimer : " + e.getMessage());
                }
            }
        });
    }

    // FENÊTRE MODALE -----------------------------------------------------------
    private void openDialog(Parent root, String title) {
        Stage stage = new Stage();
        stage.initOwner(cbFormation.getScene().getWindow());
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.showAndWait();
    }

    // MESSAGES -----------------------------------------------------------------
    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
