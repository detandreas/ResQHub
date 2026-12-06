package resqhub.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DB {

    public static Connection getConnection() throws SQLException {

        Properties db = new Properties();

        try (InputStream file = DB.class.getResourceAsStream("/db.properties")) {

            if (file == null) {
                throw new SQLException("db.properties is missing");
            }

            db.load(file);
            Class.forName("com.mysql.jdbc.Driver");

        } catch (IOException | ClassNotFoundException e) {
            throw new SQLException("Database configuration failed", e);
        }

        return DriverManager.getConnection(
            db.getProperty("url"),
            db.getProperty("user"),
            db.getProperty("password")
        );
    }
}
