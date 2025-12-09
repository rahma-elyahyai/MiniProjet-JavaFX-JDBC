package ginf.atelierjdbcjavafx.controller;

import ginf.atelierjdbcjavafx.dao.FormationDAO;
import ginf.atelierjdbcjavafx.dao.StudentDAO;
import ginf.atelierjdbcjavafx.model.Formation;
import ginf.atelierjdbcjavafx.model.Student;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class AddStudentController {

    @FXML
    private TextField txtId;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtMoyenne;

    @FXML
    private ComboBox<Formation> cbFormation;

    @FXML
    private Label lblError;

    private StudentDAO studentDAO;
    private FormationDAO formationDAO = new FormationDAO();

    private boolean editMode = false;
    private Student studentToEdit;

    @FXML
    public void initialize() {
        try {
            List<Formation> formations = formationDAO.getAll();
            cbFormation.setItems(FXCollections.observableArrayList(formations));
        } catch (SQLException e) {
            showError("Erreur lors du chargement des formations : " + e.getMessage());
        }
    }

    // appelé par MainController
    public void setStudentDAO(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    // MODE AJOUT : appelé si tu veux pré-sélectionner une formation
    public void setInitialFormation(Formation formation) {
        if (formation != null) {
            cbFormation.getSelectionModel().select(formation);
        }
    }

    // MODE EDIT : appelé par MainController quand on modifie
    public void setEditStudent(Student s, Formation formation) {
        this.editMode = true;
        this.studentToEdit = s;

        txtId.setText(s.getId());
        txtName.setText(s.getName());
        txtMoyenne.setText(String.valueOf(s.getMoyenne()));
        txtId.setDisable(true); // on ne change pas la PK

        // sélectionner la formation correspondante
        if (formation != null) {
            cbFormation.getSelectionModel().select(formation);
        } else if (cbFormation.getItems() != null) {
            cbFormation.getItems().stream()
                    .filter(f -> f.getId().equals(s.getFormationId()))
                    .findFirst()
                    .ifPresent(f -> cbFormation.getSelectionModel().select(f));
        }
    }

    @FXML
    private void onSave() {
        lblError.setVisible(false);
        lblError.setText("");

        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String moyStr = txtMoyenne.getText().trim();
            Formation selectedFormation = cbFormation.getSelectionModel().getSelectedItem();

            if (id.isEmpty() && !editMode) {
                showError("L'ID de l'étudiant est obligatoire.");
                return;
            }
            if (name.isEmpty()) {
                showError("Le nom est obligatoire.");
                return;
            }
            if (moyStr.isEmpty()) {
                showError("La moyenne est obligatoire.");
                return;
            }
            if (selectedFormation == null) {
                showError("Veuillez choisir une formation.");
                return;
            }

            double moyenne = Double.parseDouble(moyStr);
            if (moyenne < 0 || moyenne > 20) {
                showError("La moyenne doit être comprise entre 0 et 20.");
                return;
            }

            if (!editMode) {
                // AJOUT
                Student s = new Student(id, name, moyenne, selectedFormation.getId());
                studentDAO.save(s);
            } else {
                // MODIFICATION
                studentToEdit.setName(name);
                studentToEdit.setMoyenne(moyenne);
                studentToEdit.setFormationId(selectedFormation.getId());
                studentDAO.update(studentToEdit);
            }

            closeWindow();

        } catch (NumberFormatException e) {
            showError("La moyenne doit être un nombre.");
        } catch (Exception e) {
            showError("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtId.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
    }
}
