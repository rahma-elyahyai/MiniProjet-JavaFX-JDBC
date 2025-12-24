package ginf.atelierjdbcjavafx.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ginf.atelierjdbcjavafx.dao.CoursDAO;
import ginf.atelierjdbcjavafx.dao.FiliereDAO;
import ginf.atelierjdbcjavafx.dao.impl.CoursDAOImpl;
import ginf.atelierjdbcjavafx.dao.impl.FiliereDAOImpl;
import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.model.Filiere;
import ginf.atelierjdbcjavafx.util.FxAlert;

import java.util.*;
import java.util.stream.Collectors;

public class FiliereController {

    @FXML private TableView<Filiere> table;
    @FXML private TableColumn<Filiere, String> colCode;
    @FXML private TableColumn<Filiere, String> colNom;
    @FXML private TableColumn<Filiere, Integer> colNb;
    @FXML private TableColumn<Filiere, String> colDesc;

    @FXML private TextField tfCode;
    @FXML private TextField tfNom;
    @FXML private TextArea taDesc;

    @FXML private ListView<Cours> lvAllCours;
    @FXML private ListView<Cours> lvFiliereCours;

    private final FiliereDAO filiereDAO = new FiliereDAOImpl();
    private final CoursDAO coursDAO = new CoursDAOImpl();

    private Filiere selected = null;

    @FXML
    private void initialize() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNb.setCellValueFactory(new PropertyValueFactory<>("nbEleves"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Affichage ListView
        lvAllCours.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Cours item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCode() + " - " + item.getIntitule());
            }
        });
        lvFiliereCours.setCellFactory(lvAllCours.getCellFactory());

        // Sélection table
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            selected = cur;
            if (cur != null) {
                tfCode.setText(cur.getCode());
                tfNom.setText(cur.getNom());
                taDesc.setText(cur.getDescription());
                loadCoursListsForSelectedFiliere();
            }
        });

        refresh();
        loadAllCours();
    }

    @FXML
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(filiereDAO.findAllWithNbEleves()));
        } catch (Exception e) {
            FxAlert.error("Filière", e.getMessage());
        }
    }

    private void loadAllCours() {
        try {
            lvAllCours.setItems(FXCollections.observableArrayList(coursDAO.findAll()));
        } catch (Exception e) {
            FxAlert.error("Cours", e.getMessage());
        }
    }

    private void loadCoursListsForSelectedFiliere() {
        if (selected == null) return;
        try {
            List<Cours> filiereCours = filiereDAO.findCoursForFiliere(selected.getId());
            lvFiliereCours.setItems(FXCollections.observableArrayList(filiereCours));

            // All cours = tous - ceux déjà affectés
            Set<Long> already = filiereCours.stream().map(Cours::getId).collect(Collectors.toSet());
            List<Cours> all = coursDAO.findAll();
            List<Cours> remaining = all.stream().filter(c -> !already.contains(c.getId())).toList();
            lvAllCours.setItems(FXCollections.observableArrayList(remaining));

        } catch (Exception e) {
            FxAlert.error("Affectation cours", e.getMessage());
        }
    }

    @FXML
    public void newForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        tfCode.clear(); tfNom.clear(); taDesc.clear();
        lvFiliereCours.setItems(FXCollections.observableArrayList());
        loadAllCours();
    }

    @FXML
    public void save() {
        try {
            Filiere f = new Filiere();
            f.setCode(tfCode.getText().trim());
            f.setNom(tfNom.getText().trim());
            f.setDescription(taDesc.getText());

            if (f.getCode().isBlank() || f.getNom().isBlank()) {
                FxAlert.error("Validation", "Code et Nom sont obligatoires.");
                return;
            }

            filiereDAO.insert(f);
            FxAlert.info("Succès", "Filière ajoutée.");
            refresh();
            // reselect
            newForm();
        } catch (Exception e) {
            FxAlert.error("Ajouter Filière", e.getMessage());
        }
    }

    @FXML
    public void update() {
        if (selected == null) {
            FxAlert.error("Modifier", "Sélectionne une filière.");
            return;
        }
        try {
            selected.setCode(tfCode.getText().trim());
            selected.setNom(tfNom.getText().trim());
            selected.setDescription(taDesc.getText());

            if (selected.getCode().isBlank() || selected.getNom().isBlank()) {
                FxAlert.error("Validation", "Code et Nom sont obligatoires.");
                return;
            }

            filiereDAO.update(selected);
            FxAlert.info("Succès", "Filière modifiée.");
            refresh();
        } catch (Exception e) {
            FxAlert.error("Modifier Filière", e.getMessage());
        }
    }

    @FXML
    public void deleteSelected() {
        Filiere f = table.getSelectionModel().getSelectedItem();
        if (f == null) {
            FxAlert.error("Supprimer", "Sélectionne une filière.");
            return;
        }
        try {
            filiereDAO.delete(f.getId()); // interdit si élèves (règle DAO)
            FxAlert.info("Succès", "Filière supprimée.");
            newForm();
            refresh();
        } catch (Exception e) {
            FxAlert.error("Supprimer", e.getMessage());
        }
    }

    @FXML
    public void addCoursToFiliere() {
        Cours c = lvAllCours.getSelectionModel().getSelectedItem();
        if (c == null) return;
        lvAllCours.getItems().remove(c);
        lvFiliereCours.getItems().add(c);
    }

    @FXML
    public void removeCoursFromFiliere() {
        Cours c = lvFiliereCours.getSelectionModel().getSelectedItem();
        if (c == null) return;
        lvFiliereCours.getItems().remove(c);
        lvAllCours.getItems().add(c);
    }

    @FXML
    public void saveCoursForFiliere() {
        if (selected == null) {
            FxAlert.error("Affectation", "Sélectionne une filière d'abord.");
            return;
        }
        try {
            List<Long> ids = lvFiliereCours.getItems().stream().map(Cours::getId).toList();
            filiereDAO.setCoursForFiliere(selected.getId(), ids); // transaction DAO
            FxAlert.info("Succès", "Affectation cours sauvegardée.");
            loadCoursListsForSelectedFiliere();
        } catch (Exception e) {
            FxAlert.error("Affectation", e.getMessage());
        }
    }
}

