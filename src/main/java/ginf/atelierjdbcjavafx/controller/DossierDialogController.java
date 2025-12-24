package ginf.atelierjdbcjavafx.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Window;
import ginf.atelierjdbcjavafx.dao.DossierDAO;
import ginf.atelierjdbcjavafx.dao.impl.DossierDAOImpl;
import ginf.atelierjdbcjavafx.model.DossierAdministratif;
import ginf.atelierjdbcjavafx.model.Eleve;
import ginf.atelierjdbcjavafx.util.FxAlert;

import java.time.LocalDate;

public class DossierDialogController {

    @FXML private DialogPane dialogPane;

    @FXML private Label lbEleve;
    @FXML private TextField tfNumero;
    @FXML private DatePicker dpDate;

    private Eleve eleve;
    private DossierAdministratif dossier;

    private final DossierDAO dossierDAO = new DossierDAOImpl();

    @FXML
    private void initialize() {

        // Récupérer les boutons du DialogPane via ButtonData
        Button btnSave = (Button) dialogPane.getButtonTypes().stream()
                .filter(bt -> bt.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                .findFirst()
                .map(bt -> dialogPane.lookupButton(bt))
                .orElse(null);

        Button btnCancel = (Button) dialogPane.getButtonTypes().stream()
                .filter(bt -> bt.getButtonData() == ButtonBar.ButtonData.CANCEL_CLOSE)
                .findFirst()
                .map(bt -> dialogPane.lookupButton(bt))
                .orElse(null);

        if (btnSave != null) {
            btnSave.addEventFilter(ActionEvent.ACTION, e -> {
                boolean ok = saveInternal();
                if (!ok) e.consume(); // bloque fermeture si erreur
            });
        }

        if (btnCancel != null) {
            btnCancel.addEventFilter(ActionEvent.ACTION, e -> closeWindow());
        }
    }

    public void setEleve(Eleve e) {
        this.eleve = e;
        lbEleve.setText("Élève : " + e.getNom() + " " + e.getPrenom());
        loadDossier();
    }

    private void loadDossier() {
        try {
            dossier = dossierDAO.findByEleveId(eleve.getId());
            if (dossier != null) {
                tfNumero.setText(dossier.getNumeroInscription());
                dpDate.setValue(dossier.getDateCreation());
            } else {
                dpDate.setValue(LocalDate.now());
            }
        } catch (RuntimeException ex) {
            FxAlert.error("Dossier", ex.getMessage());
        }
    }

    private boolean saveInternal() {
        if (eleve == null) {
            FxAlert.error("Dossier", "Aucun élève sélectionné.");
            return false;
        }
        if (tfNumero.getText() == null || tfNumero.getText().isBlank() || dpDate.getValue() == null) {
            FxAlert.error("Validation", "Numéro d'inscription et date sont obligatoires.");
            return false;
        }

        try {
            if (dossier == null) {
                dossier = new DossierAdministratif();
                dossier.setEleveId(eleve.getId());
            }

            dossier.setNumeroInscription(tfNumero.getText().trim());
            dossier.setDateCreation(dpDate.getValue());

            dossierDAO.saveOrUpdate(dossier);
            FxAlert.info("Succès", "Dossier sauvegardé.");
            return true;

        } catch (RuntimeException ex) {
            FxAlert.error("Sauvegarde", ex.getMessage());
            return false;
        }
    }

    private void closeWindow() {
        Window w = dialogPane.getScene() != null ? dialogPane.getScene().getWindow() : null;
        if (w != null) w.hide();
    }
}
