package ginf.atelierjdbcjavafx.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import ginf.atelierjdbcjavafx.util.FxAlert;

public class MainController {

    @FXML private StackPane contentPane;

    @FXML
    private void initialize() {
        load("/ginf/atelierjdbcjavafx/DashboardView.fxml");
    }
    @FXML public void goDashboard() { load("/ginf/atelierjdbcjavafx/view/DossierDialog.fxml"); }
    @FXML public void goFilieres()   { load("/ginf/atelierjdbcjavafx/view/FiliereView.fxml"); }
    @FXML public void goEleves()     { load("/ginf/atelierjdbcjavafx/view/EleveView.fxml"); }
    @FXML public void goCours()      { load("/ginf/atelierjdbcjavafx/view/CoursView.fxml"); }
    @FXML
    public void goDossiers() {
        load("/ginf/atelierjdbcjavafx/view/DossierView.fxml");
    }

    private void load(String fxml) {
        try {
            Node node = FXMLLoader.load(getClass().getResource(fxml));
            contentPane.getChildren().setAll(node);
        } catch (Exception e) {
            e.printStackTrace();
            FxAlert.error("Navigation", "Impossible de charger : " + fxml + "\n" + e.getMessage());
        }

    }
}
