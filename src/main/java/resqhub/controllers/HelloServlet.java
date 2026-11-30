package resqhub.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Smoke test: reports which Java, Tomcat, MySQL and MySQL driver the application runs on. */
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("javaVersion", System.getProperty("java.version"));
        request.setAttribute("serverInfo", getServletContext().getServerInfo());
        addDatabaseInfo(request);
        request.getRequestDispatcher("/resqhub/hello.jsp").forward(request, response);
    }

    /** Sets mysqlVersion and driverVersion, or puts the reason it couldn't in mysqlVersion. */
    private void addDatabaseInfo(HttpServletRequest request) {
        try (InputStream file = getClass().getResourceAsStream("/db.properties")) {
            if (file == null) {
                request.setAttribute("mysqlVersion", "NOT CONFIGURED: src/main/resources/db.properties is missing");
                return;
            }
            Properties db = new Properties();
            db.load(file);
            // Required: Tomcat does not register drivers from its lib folder automatically
            Class.forName("com.mysql.jdbc.Driver");
            try (Connection connection = DriverManager.getConnection(
                         db.getProperty("url"), db.getProperty("user"), db.getProperty("password"));
                 Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("SELECT VERSION()")) {
                result.next();
                request.setAttribute("mysqlVersion", result.getString(1));
                request.setAttribute("driverVersion", connection.getMetaData().getDriverVersion());
            }
        } catch (IOException | ClassNotFoundException | SQLException e) {
            getServletContext().log("MySQL check failed", e);
            request.setAttribute("mysqlVersion", "NOT CONNECTED: " + e);
        }
    }
}
