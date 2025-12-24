package ginf.atelierjdbcjavafx.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ginf.atelierjdbcjavafx.dao.DossierDAO;
import ginf.atelierjdbcjavafx.dao.EleveDAO;
import ginf.atelierjdbcjavafx.dao.impl.DossierDAOImpl;
import ginf.atelierjdbcjavafx.dao.impl.EleveDAOImpl;
import ginf.atelierjdbcjavafx.model.DossierAdministratif;
import ginf.atelierjdbcjavafx.model.Eleve;
import ginf.atelierjdbcjavafx.util.FxAlert;

import java.time.LocalDate;
import java.util.List;

public class DossierController {

    @FXML private TableView<DossierAdministratif> table;
    @FXML private TableColumn<DossierAdministratif, String> colEleve;
    @FXML private TableColumn<DossierAdministratif, String> colNumero;
    @FXML private TableColumn<DossierAdministratif, LocalDate> colDate;

    @FXML private ComboBox<Eleve> cbEleve;
    @FXML private TextField tfNumero;
    @FXML private DatePicker dpDate;

    private final DossierDAO dossierDAO = new DossierDAOImpl();
    private final EleveDAO eleveDAO = new EleveDAOImpl();

    private DossierAdministratif selected = null;

    @FXML
    private void initialize() {

        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroInscription"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));

        // Colonne élève (nom + prénom)
        colEleve.setCellValueFactory(cell -> {
            String v = cell.getValue().getEleveNom() + " " + cell.getValue().getElevePrenom();
            return new javafx.beans.property.SimpleStringProperty(v);
        });

        // ComboBox Eleve affichage
        cbEleve.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Eleve item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getMatricule() + " - " + item.getNom() + " " + item.getPrenom());
            }
        });
        cbEleve.setButtonCell(cbEleve.getCellFactory().call(null));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            selected = cur;
            if (cur != null) fillForm(cur);
        });

        loadEleves();
        refresh();
        newForm();
    }

    private void loadEleves() {
        try {
            List<Eleve> eleves = eleveDAO.findAll(); // ou findAllJoinFiliere() si tu as
            cbEleve.setItems(FXCollections.observableArrayList(eleves));
        } catch (Exception e) {
            FxAlert.error("Élèves", e.getMessage());
        }
    }

    @FXML
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(dossierDAO.findAllWithEleve()));
        } catch (Exception e) {
            FxAlert.error("Dossiers", e.getMessage());
        }
    }

    private void fillForm(DossierAdministratif d) {
        tfNumero.setText(d.getNumeroInscription());
        dpDate.setValue(d.getDateCreation());

        // sélectionner l'élève dans combo
        Eleve found = cbEleve.getItems().stream()
                .filter(e -> e.getId() == d.getEleveId())
                .findFirst().orElse(null);
        cbEleve.getSelectionModel().select(found);
    }

    @FXML
    public void newForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        cbEleve.getSelectionModel().clearSelection();
        tfNumero.clear();
        dpDate.setValue(LocalDate.now());
    }

    @FXML
    public void save() {
        try {
            Eleve e = cbEleve.getSelectionModel().getSelectedItem();
            if (e == null || tfNumero.getText().isBlank() || dpDate.getValue() == null) {
                FxAlert.error("Validation", "Élève, numéro et date sont obligatoires.");
                return;
            }

            // règle 1-1 : interdire si déjà dossier
            if (dossierDAO.existsForEleve(e.getId())) {
                FxAlert.error("Règle 1–1", "Cet élève a déjà un dossier. Utilise Modifier.");
                return;
            }

            DossierAdministratif d = new DossierAdministratif();
            d.setEleveId(e.getId());
            d.setNumeroInscription(tfNumero.getText().trim());
            d.setDateCreation(dpDate.getValue());

            dossierDAO.insert(d);
            FxAlert.info("Succès", "Dossier ajouté.");
            refresh();
            newForm();

        } catch (Exception ex) {
            FxAlert.error("Ajout dossier", ex.getMessage());
        }
    }

    @FXML
    public void update() {
        if (selected == null) {
            FxAlert.error("Modifier", "Sélectionne un dossier dans la table.");
            return;
        }
        try {
            Eleve e = cbEleve.getSelectionModel().getSelectedItem();
            if (e == null || tfNumero.getText().isBlank() || dpDate.getValue() == null) {
                FxAlert.error("Validation", "Élève, numéro et date sont obligatoires.");
                return;
            }

            // ne pas changer vers un élève qui a déjà un autre dossier
            if (e.getId() != selected.getEleveId() && dossierDAO.existsForEleve(e.getId())) {
                FxAlert.error("Règle 1–1", "Cet élève a déjà un dossier.");
                return;
            }

            selected.setEleveId(e.getId());
            selected.setNumeroInscription(tfNumero.getText().trim());
            selected.setDateCreation(dpDate.getValue());

            dossierDAO.update(selected);
            FxAlert.info("Succès", "Dossier modifié.");
            refresh();

        } catch (Exception ex) {
            FxAlert.error("Modifier dossier", ex.getMessage());
        }
    }

    @FXML
    public void deleteSelected() {
        DossierAdministratif d = table.getSelectionModel().getSelectedItem();
        if (d == null) {
            FxAlert.error("Supprimer", "Sélectionne un dossier.");
            return;
        }
        try {
            dossierDAO.delete(d.getId());
            FxAlert.info("Succès", "Dossier supprimé.");
            refresh();
            newForm();
        } catch (Exception ex) {
            FxAlert.error("Supprimer", ex.getMessage());
        }
    }
}
