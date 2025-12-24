package ginf.atelierjdbcjavafx.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static DBConnection instance;
    private Connection connection;

    private static  final String URL = "jdbc:mysql://localhost:3307/examen_fx_jdbc";
    private static  final String USER = "root";
    private static  final String PASSWORD = "Root1234!";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
