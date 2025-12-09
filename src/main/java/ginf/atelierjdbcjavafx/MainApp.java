package ginf.atelierjdbcjavafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(
                MainApp.class.getResource("/ginf/atelierjdbcjavafx/login-view.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 900, 850);

        scene.getStylesheets().add(
                MainApp.class.getResource("/ginf/atelierjdbcjavafx/style.css").toExternalForm()
        );

        stage.setTitle("Connexion");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
