package ginf.atelierjdbcjavafx.controller;

import ginf.atelierjdbcjavafx.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    private void onLogin() {
        lblError.setVisible(false);
        lblError.setText("");

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        // 🔐 Authentification simple (à améliorer plus tard si tu veux, avec BD)
        if (isValidCredentials(username, password)) {
            openMainWindow();
        } else {
            lblError.setText("Nom d'utilisateur ou mot de passe incorrect.");
            lblError.setVisible(true);
        }
    }

    private boolean isValidCredentials(String username, String password) {
        // ✳️ Ici tu choisis les identifiants valides
        // Par exemple : admin / admin123
        return "admin".equals(username) && "admin123".equals(password);
    }

    private void openMainWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/ginf/atelierjdbcjavafx/main-view.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) txtUsername.getScene().getWindow();

            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(
                    MainApp.class.getResource("/ginf/atelierjdbcjavafx/style.css").toExternalForm()
            );

            stage.setTitle("Gestion des formations & étudiants");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            lblError.setText("Erreur lors du chargement de l'application.");
            lblError.setVisible(true);
            e.printStackTrace();
        }
    }
}
