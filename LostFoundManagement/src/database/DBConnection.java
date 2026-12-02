package database;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Singleton Database Connection Manager using JDBC and MySQL.
 * Loads configuration from database.properties or falls back to standard defaults.
 */
public class DBConnection {

    private static String host = "localhost";
    private static String port = "3306";
    private static String dbName = "lost_found_db";
    private static String user = "root";
    private static String password = "root";
    private static String options = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";

    private static Connection connection = null;

    static {
        loadProperties();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[DBConnection] MySQL JDBC Driver not found in classpath. " + e.getMessage());
        }
    }

    private DBConnection() {
        // Private constructor for singleton
    }

    /**
     * Loads database configuration from database.properties if available.
     */
    public static void loadProperties() {
        Properties props = new Properties();
        File propFile = new File("database.properties");
        if (propFile.exists()) {
            try (InputStream in = new FileInputStream(propFile)) {
                props.load(in);
                host = props.getProperty("db.host", host);
                port = props.getProperty("db.port", port);
                dbName = props.getProperty("db.name", dbName);
                user = props.getProperty("db.user", user);
                password = props.getProperty("db.password", password);
            } catch (Exception e) {
                System.err.println("[DBConnection] Could not read database.properties: " + e.getMessage());
            }
        }
    }

    /**
     * Saves current database configuration to database.properties file.
     */
    public static void saveProperties() {
        Properties props = new Properties();
        File propFile = new File("database.properties");
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(propFile)) {
            props.setProperty("db.host", host);
            props.setProperty("db.port", port);
            props.setProperty("db.name", dbName);
            props.setProperty("db.user", user);
            props.setProperty("db.password", password);
            props.setProperty("db.useSSL", "false");
            props.setProperty("db.allowPublicKeyRetrieval", "true");
            props.setProperty("db.serverTimezone", "UTC");
            props.store(out, "MySQL Database Connection Settings");
        } catch (Exception e) {
            System.err.println("[DBConnection] Could not save database.properties: " + e.getMessage());
        }
    }

    /**
     * Updates the database credentials dynamically and persists them.
     */
    public static void configure(String newHost, String newPort, String newDbName, String newUser, String newPassword) {
        closeConnection();
        host = (newHost != null && !newHost.trim().isEmpty()) ? newHost.trim() : host;
        port = (newPort != null && !newPort.trim().isEmpty()) ? newPort.trim() : port;
        dbName = (newDbName != null && !newDbName.trim().isEmpty()) ? newDbName.trim() : dbName;
        user = (newUser != null && !newUser.trim().isEmpty()) ? newUser.trim() : "root";
        password = newPassword != null ? newPassword : "";
        saveProperties();
    }

    /**
     * Returns an active Connection object, reconnecting if closed.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + options;
            try {
                connection = DriverManager.getConnection(url, user, password);
            } catch (SQLException e) {
                // If the database does not exist yet, attempt to connect to MySQL server root and create it
                if (e.getErrorCode() == 1049) { // 1049 = Unknown database
                    createDatabaseIfNotExists();
                    connection = DriverManager.getConnection(url, user, password);
                } else {
                    throw e;
                }
            }
        }
        return connection;
    }

    /**
     * Creates a fresh standalone connection (useful for parallel threads or isolated transactions).
     */
    public static Connection getNewConnection() throws SQLException {
        String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + options;
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Attempts to create the database if it doesn't already exist.
     */
    private static void createDatabaseIfNotExists() {
        String rootUrl = "jdbc:mysql://" + host + ":" + port + "/" + options;
        try (Connection rootConn = DriverManager.getConnection(rootUrl, user, password);
             Statement stmt = rootConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;");
            System.out.println("[DBConnection] Created database: " + dbName);
        } catch (SQLException e) {
            System.err.println("[DBConnection] Failed to auto-create database: " + e.getMessage());
        }
    }

    /**
     * Tests if the database connection can be established.
     * Returns null if successful, or the error message string if failed.
     */
    public static String testConnection() {
        try (Connection testConn = getNewConnection()) {
            return (testConn != null && !testConn.isClosed()) ? null : "Could not open connection";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    /**
     * Closes the active connection safely.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    // Getters for configuration display in UI
    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getDbName() { return dbName; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}
