module ginf.atelierjdbcjavafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens ginf.atelierjdbcjavafx to javafx.fxml;
    opens ginf.atelierjdbcjavafx.controller to javafx.fxml;
    opens ginf.atelierjdbcjavafx.model to javafx.base;

    exports ginf.atelierjdbcjavafx;
    exports ginf.atelierjdbcjavafx.controller;

}