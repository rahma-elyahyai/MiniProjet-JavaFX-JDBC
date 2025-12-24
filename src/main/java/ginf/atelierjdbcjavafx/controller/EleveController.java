package ginf.atelierjdbcjavafx.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.util.Callback;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ginf.atelierjdbcjavafx.dao.EleveDAO;
import ginf.atelierjdbcjavafx.dao.FiliereDAO;
import ginf.atelierjdbcjavafx.dao.impl.EleveDAOImpl;
import ginf.atelierjdbcjavafx.dao.impl.FiliereDAOImpl;
import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.model.Eleve;
import ginf.atelierjdbcjavafx.model.Filiere;
import ginf.atelierjdbcjavafx.model.StatutEleve;
import ginf.atelierjdbcjavafx.util.FxAlert;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class EleveController {

    @FXML private TableView<Eleve> table;
    @FXML private TableColumn<Eleve, String> colMat;
    @FXML private TableColumn<Eleve, String> colNom;
    @FXML private TableColumn<Eleve, String> colPrenom;
    @FXML private TableColumn<Eleve, StatutEleve> colStatut;
    @FXML private TableColumn<Eleve, String> colFiliere;

    @FXML private TextField tfMat;
    @FXML private TextField tfNom;
    @FXML private TextField tfPrenom;
    @FXML private TextField tfEmail;

    @FXML private ComboBox<StatutEleve> cbStatut;
    @FXML private ComboBox<Filiere> cbFiliere;

    @FXML private ListView<Cours> lvCoursFiliere;
    @FXML private ListView<Cours> lvCoursEleve;

    private final EleveDAO eleveDAO = new EleveDAOImpl();
    private final FiliereDAO filiereDAO = new FiliereDAOImpl();

    private Eleve selected = null;

    @FXML
    private void initialize() {
        colMat.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colFiliere.setCellValueFactory(cell -> {
            String v = cell.getValue().getFiliereCode() + " - " + cell.getValue().getFiliereNom();
            return new javafx.beans.property.SimpleStringProperty(v);
        });

        cbStatut.setItems(FXCollections.observableArrayList(StatutEleve.values()));
        cbStatut.getSelectionModel().select(StatutEleve.ACTIF);

        cbFiliere.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Filiere item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCode() + " - " + item.getNom());
            }
        });
        cbFiliere.setButtonCell(cbFiliere.getCellFactory().call(null));

        // ListView cell rendering
        // ListView cell rendering (compatible JavaFX/Java, sans problème de typage)
        Callback<ListView<Cours>, ListCell<Cours>> coursCellFactory = new Callback<>() {
            @Override
            public ListCell<Cours> call(ListView<Cours> lv) {
                return new ListCell<>() {
                    @Override
                    protected void updateItem(Cours item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.getCode() + " - " + item.getIntitule());
                    }
                };
            }
        };

        lvCoursFiliere.setCellFactory(coursCellFactory);
        lvCoursEleve.setCellFactory(coursCellFactory);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            selected = cur;
            if (cur != null) {
                fillForm(cur);
                reloadCoursLists();
            }
        });

        // Quand on change filière dans formulaire => recharge les cours proposés
        cbFiliere.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            if (cur != null) {
                reloadCoursFiliereOnly(cur.getId());
            }
        });

        loadFilieresCombo();
        refresh();
    }

    private void loadFilieresCombo() {
        try {
            List<Filiere> filieres = filiereDAO.findAllWithNbEleves();
            cbFiliere.setItems(FXCollections.observableArrayList(filieres));
        } catch (Exception e) {
            FxAlert.error("Filières", e.getMessage());
        }
    }

    @FXML
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(eleveDAO.findAllJoinFiliere()));
        } catch (Exception e) {
            FxAlert.error("Élèves", e.getMessage());
        }
    }

    private void fillForm(Eleve e) {
        tfMat.setText(e.getMatricule());
        tfNom.setText(e.getNom());
        tfPrenom.setText(e.getPrenom());
        tfEmail.setText(e.getEmail());
        cbStatut.getSelectionModel().select(e.getStatut());

        // sélectionner filière dans combo
        Filiere found = cbFiliere.getItems().stream()
                .filter(f -> f.getId() == e.getFiliereId())
                .findFirst().orElse(null);
        cbFiliere.getSelectionModel().select(found);
    }

    @FXML
    public void newForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        tfMat.clear(); tfNom.clear(); tfPrenom.clear(); tfEmail.clear();
        cbStatut.getSelectionModel().select(StatutEleve.ACTIF);
        cbFiliere.getSelectionModel().clearSelection();
        lvCoursFiliere.setItems(FXCollections.observableArrayList());
        lvCoursEleve.setItems(FXCollections.observableArrayList());
    }

    @FXML
    public void save() {
        try {
            String mat = tfMat.getText().trim();
            String nom = tfNom.getText().trim();
            String prenom = tfPrenom.getText().trim();
            Filiere fil = cbFiliere.getSelectionModel().getSelectedItem();
            StatutEleve st = cbStatut.getSelectionModel().getSelectedItem();

            if (mat.isBlank() || nom.isBlank() || prenom.isBlank() || fil == null || st == null) {
                FxAlert.error("Validation", "Matricule, Nom, Prénom, Statut et Filière sont obligatoires.");
                return;
            }

            Eleve e = new Eleve();
            e.setMatricule(mat);
            e.setNom(nom);
            e.setPrenom(prenom);
            e.setEmail(tfEmail.getText());
            e.setStatut(st);
            e.setFiliereId(fil.getId());

            eleveDAO.insert(e);
            FxAlert.info("Succès", "Élève ajouté.");
            refresh();
            newForm();
        } catch (Exception ex) {
            FxAlert.error("Ajouter élève", ex.getMessage());
        }
    }

    @FXML
    public void update() {
        if (selected == null) {
            FxAlert.error("Modifier", "Sélectionne un élève.");
            return;
        }
        try {
            Filiere fil = cbFiliere.getSelectionModel().getSelectedItem();
            StatutEleve st = cbStatut.getSelectionModel().getSelectedItem();

            selected.setMatricule(tfMat.getText().trim());
            selected.setNom(tfNom.getText().trim());
            selected.setPrenom(tfPrenom.getText().trim());
            selected.setEmail(tfEmail.getText());
            selected.setStatut(st);
            selected.setFiliereId(fil != null ? fil.getId() : 0);

            if (selected.getMatricule().isBlank() || selected.getNom().isBlank() || selected.getPrenom().isBlank() || fil == null || st == null) {
                FxAlert.error("Validation", "Matricule, Nom, Prénom, Statut et Filière sont obligatoires.");
                return;
            }

            eleveDAO.update(selected);
            FxAlert.info("Succès", "Élève modifié.");

            refresh();
            // Recharger cours proposés (si filière changée)
            reloadCoursLists();

        } catch (Exception ex) {
            FxAlert.error("Modifier élève", ex.getMessage());
        }
    }

    @FXML
    public void deleteSelected() {
        Eleve e = table.getSelectionModel().getSelectedItem();
        if (e == null) {
            FxAlert.error("Supprimer", "Sélectionne un élève.");
            return;
        }
        try {
            eleveDAO.delete(e.getId());
            FxAlert.info("Succès", "Élève supprimé.");
            refresh();
            newForm();
        } catch (Exception ex) {
            FxAlert.error("Supprimer élève", ex.getMessage());
        }
    }

    // ----------- Partie cours (inscription) -----------

    private void reloadCoursFiliereOnly(long filiereId) {
        try {
            // cours proposés par la filière = filiereDAO.findCoursForFiliere()
            List<Cours> proposes = filiereDAO.findCoursForFiliere(filiereId);
            lvCoursFiliere.setItems(FXCollections.observableArrayList(proposes));
        } catch (Exception ex) {
            FxAlert.error("Cours filière", ex.getMessage());
        }
    }

    private void reloadCoursLists() {
        if (selected == null) return;
        try {
            // cours inscrits
            List<Cours> inscrits = eleveDAO.findCoursInscrits(selected.getId());
            lvCoursEleve.setItems(FXCollections.observableArrayList(inscrits));

            // cours proposés par sa filière, en retirant ceux déjà inscrits
            List<Cours> proposes = filiereDAO.findCoursForFiliere(selected.getFiliereId());
            Set<Long> already = inscrits.stream().map(Cours::getId).collect(Collectors.toSet());
            List<Cours> remaining = proposes.stream().filter(c -> !already.contains(c.getId())).toList();
            lvCoursFiliere.setItems(FXCollections.observableArrayList(remaining));

        } catch (Exception ex) {
            FxAlert.error("Inscription cours", ex.getMessage());
        }
    }

    @FXML
    public void inscrireCours() {
        Cours c = lvCoursFiliere.getSelectionModel().getSelectedItem();
        if (c == null) return;
        lvCoursFiliere.getItems().remove(c);
        lvCoursEleve.getItems().add(c);
    }

    @FXML
    public void retirerCours() {
        Cours c = lvCoursEleve.getSelectionModel().getSelectedItem();
        if (c == null) return;
        lvCoursEleve.getItems().remove(c);
        lvCoursFiliere.getItems().add(c);
    }

    @FXML
    public void saveInscription() {
        if (selected == null) {
            FxAlert.error("Inscription", "Sélectionne un élève.");
            return;
        }
        try {
            // DAO fait :
            // - interdit si SUSPENDU
            // - vérifie cours dans filière
            // - transaction delete+insert
            List<Long> ids = lvCoursEleve.getItems().stream().map(Cours::getId).toList();
            eleveDAO.inscrireCoursTransactionnel(selected.getId(), ids);

            FxAlert.info("Succès", "Inscription sauvegardée.");
            reloadCoursLists();
        } catch (Exception ex) {
            FxAlert.error("Inscription", ex.getMessage());
        }
    }

    // ----------- Dossier administratif (1-1) -----------

    @FXML
    public void openDossierDialog() {
        if (selected == null) {
            FxAlert.error("Dossier", "Sélectionne un élève.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ginf/atelierjdbcjavafx/view/DossierDialog.fxml"));
            DialogPane pane = loader.load();

            DossierDialogController ctrl = loader.getController();
            ctrl.setEleve(selected);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Dossier administratif");
            dialog.setDialogPane(pane);
            dialog.initModality(Modality.APPLICATION_MODAL);

            dialog.showAndWait();
        } catch (Exception ex) {
            FxAlert.error("Dossier", ex.getMessage());
        }
    }
}

