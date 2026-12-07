package eventplanner.entity;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Entity tier: server-only JDBC connection factory. A connection per operation. */
public final class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        if (!url.startsWith("jdbc:mysql:")) throw new IllegalArgumentException("A MySQL JDBC URL is required.");
        this.url = url; this.user = user; this.password = password;
    }

    public static Database fromConfiguration() throws IOException {
        Properties settings = new Properties();
        Path path = Path.of(System.getProperty("eventplanner.config", "config/database.properties"));
        if (Files.isRegularFile(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) { settings.load(reader); }
        }
        return new Database(value("EVENTPLANNER_DB_URL", settings, "db.url", "jdbc:mysql://127.0.0.1:3306/eventplanner?connectTimeout=5000&socketTimeout=10000&characterEncoding=UTF-8"),
                value("EVENTPLANNER_DB_USER", settings, "db.user", "eventplanner"),
                value("EVENTPLANNER_DB_PASSWORD", settings, "db.password", ""));
    }

    private static String value(String env, Properties settings, String key, String fallback) {
        String value = System.getenv(env);
        return value == null ? settings.getProperty(key, fallback) : value;
    }

    public Connection connect() throws SQLException { return DriverManager.getConnection(url, user, password); }
}
