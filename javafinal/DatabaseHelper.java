import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {

    private static final String URL =
            System.getenv("ENDMIN_DB_URL");

    private static final String USER =
            System.getenv("ENDMIN_DB_USER");

    private static final String PASS =
            System.getenv("ENDMIN_DB_PASSWORD");

    public static boolean isConfigured() {

        return URL != null && !URL.isBlank()
                && USER != null && !USER.isBlank()
                && PASS != null && !PASS.isBlank();
    }

    public static Connection getConnection() throws SQLException {

        // Prevent MySQL connections in portfolio demo mode
        if (Boolean.getBoolean("endmin.demo")) {
            throw new SQLException(
                    "Database connections are disabled in demo mode."
            );
        }

        if (!isConfigured()) {
            throw new SQLException(
                    "Database environment variables are not configured."
            );
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {

            throw new SQLException(
                    "MySQL JDBC driver not found.",
                    e
            );
        }

        return DriverManager.getConnection(URL, USER, PASS);
    }
}