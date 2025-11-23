package jensen.quyen.chatapp.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton som läser db-url, user och password från application.properties
 * (main-resources eller test-resources) och ger en Connection.
 */
public class DatabaseUtil {

    private static DatabaseUtil instance;
    private final Properties props = new Properties();

    private DatabaseUtil() {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new RuntimeException("Kunde inte hitta application.properties på classpath!");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Kunde inte läsa application.properties", e);
        }
    }

    public static synchronized DatabaseUtil getInstance() {
        if (instance == null) {
            instance = new DatabaseUtil();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }
}
