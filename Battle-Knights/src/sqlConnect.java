import java.io.*;
import java.sql.*;
import java.util.Properties;

public class sqlConnect {
    private static final String CONFIG = "config.txt";
    private static String url;
    private static String user;
    private static String pass;

    static {
        Properties prop = new Properties();

        try (InputStream input = new FileInputStream(CONFIG)) {
            prop.load(input);

            String host = prop.getProperty("host", "localhost").trim();
            String port = prop.getProperty("port", "3306").trim();
            String dbName = prop.getProperty("dbName", "").trim();
            user = prop.getProperty("user", "").trim();
            pass = prop.getProperty("pass", "").trim();

            url = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                    + "?useSSL=false&serverTimezone=UTC";
        } catch (IOException e) {
            System.err.println("couldn't read " + CONFIG + " file");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }
}