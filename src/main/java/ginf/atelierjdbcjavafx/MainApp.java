package ginf.atelierjdbcjavafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

        public class MainApp extends Application {

            @Override
            public void start(Stage stage) throws Exception {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ginf/atelierjdbcjavafx/MainView.fxml"));
                Scene scene = new Scene(loader.load(), 1100, 700);
                stage.setTitle("Gestion Académique - JavaFX + JDBC");
                stage.setScene(scene);
                stage.show();
            }

            public static void main(String[] args) {
                launch(args);
            }
        }
