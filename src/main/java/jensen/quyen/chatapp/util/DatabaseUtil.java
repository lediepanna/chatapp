package jensen.quyen.chatapp.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DatabaseUtil {
    private static DatabaseUtil instance;
    private final String url;
    private final String username;
    private final String password;

    private DatabaseUtil() {
        Properties props = new Properties();
        try (InputStream in = DatabaseUtil.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) throw new RuntimeException("application.properties saknas i classpath");
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Kunde inte läsa application.properties", e);
        }
        this.url = props.getProperty("db.url");
        this.username = props.getProperty("db.username");
        this.password = props.getProperty("db.password");
    }

    public static synchronized DatabaseUtil getInstance() {
        if (instance == null) instance = new DatabaseUtil();
        return instance;
    }

    public Connection getConnection() throws java.sql.SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
