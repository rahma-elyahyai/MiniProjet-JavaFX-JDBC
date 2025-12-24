package ginf.atelierjdbcjavafx.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ginf.atelierjdbcjavafx.dao.CoursDAO;
import ginf.atelierjdbcjavafx.dao.impl.CoursDAOImpl;
import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.util.FxAlert;

public class CoursController {

    @FXML private TableView<Cours> table;
    @FXML private TableColumn<Cours, String> colCode;
    @FXML private TableColumn<Cours, String> colIntitule;

    @FXML private TextField tfCode;
    @FXML private TextField tfIntitule;

    private final CoursDAO coursDAO = new CoursDAOImpl();
    private Cours selected = null;

    @FXML
    private void initialize() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colIntitule.setCellValueFactory(new PropertyValueFactory<>("intitule"));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            selected = cur;
            if (cur != null) {
                tfCode.setText(cur.getCode());
                tfIntitule.setText(cur.getIntitule());
            }
        });

        refresh();
    }

    @FXML
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(coursDAO.findAll()));
        } catch (Exception e) {
            FxAlert.error("Cours", e.getMessage());
        }
    }

    @FXML
    public void newForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        tfCode.clear();
        tfIntitule.clear();
    }

    @FXML
    public void save() {
        try {
            String code = tfCode.getText().trim();
            String intitule = tfIntitule.getText().trim();

            if (code.isBlank() || intitule.isBlank()) {
                FxAlert.error("Validation", "Code et Intitulé sont obligatoires.");
                return;
            }

            Cours c = new Cours();
            c.setCode(code);
            c.setIntitule(intitule);

            coursDAO.insert(c);
            FxAlert.info("Succès", "Cours ajouté.");
            refresh();
            newForm();
        } catch (Exception e) {
            FxAlert.error("Ajouter cours", e.getMessage());
        }
    }

    @FXML
    public void update() {
        if (selected == null) {
            FxAlert.error("Modifier", "Sélectionne un cours.");
            return;
        }
        try {
            selected.setCode(tfCode.getText().trim());
            selected.setIntitule(tfIntitule.getText().trim());

            if (selected.getCode().isBlank() || selected.getIntitule().isBlank()) {
                FxAlert.error("Validation", "Code et Intitulé sont obligatoires.");
                return;
            }

            coursDAO.update(selected);
            FxAlert.info("Succès", "Cours modifié.");
            refresh();
        } catch (Exception e) {
            FxAlert.error("Modifier cours", e.getMessage());
        }
    }

    @FXML
    public void deleteSelected() {
        Cours c = table.getSelectionModel().getSelectedItem();
        if (c == null) {
            FxAlert.error("Supprimer", "Sélectionne un cours.");
            return;
        }
        try {
            coursDAO.delete(c.getId());
            FxAlert.info("Succès", "Cours supprimé.");
            refresh();
            newForm();
        } catch (Exception e) {
            FxAlert.error("Supprimer cours", e.getMessage());
        }
    }
}

