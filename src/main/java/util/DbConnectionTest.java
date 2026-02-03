package util;

import java.sql.SQLException;

public class DbConnectionTest {
    public static void main(String[] args) {
        DatabaseConnectionManager manager =
                new DatabaseConnectionManager(
                        "jdbc:postgresql://localhost:5432/resume_storage",
                        "postgres",
                        "123"
                );

        try (var connection = manager.getConnection()) {
            System.out.println("Connected: " + !connection.isClosed());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
