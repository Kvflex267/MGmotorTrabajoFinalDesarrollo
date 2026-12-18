package cl.duoc.mgmotor.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = System.getenv().getOrDefault(
            "MG_DB_URL", "jdbc:mysql://localhost:3306/mg_motor_db?useSSL=false&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("MG_DB_USER", "mg_admin");
    private static final String PASS = System.getenv().getOrDefault("MG_DB_PASSWORD", "AdminPass2025*");

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
