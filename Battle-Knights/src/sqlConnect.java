import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.sql.*;

public class sqlConnect {
    private static Connection conn = null;
    private static final String Config = "config.txt";

    static {
        Properties prop = new Properties();

        try(InputStream input = new FileInputStream(Config)) {
            prop.load(input);

            String host = prop.getProperty("host", "localhost").trim();
            String port = prop.getProperty("port", "3306").trim();
            String dbName = prop.getProperty("dbName", "").trim();
            String user = prop.getProperty("user", "").trim();
            String pass = prop.getProperty("pass", "").trim();

            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&serverTimezone=UTC";

            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, user, pass);
            System.out.println("mySQL db connection is successful");
        } catch (IOException e) {
            System.err.println("couldn't read " + Config + " file");
            e.printStackTrace();
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("mySQL db connection failed");
            e.printStackTrace();
        }
    }
    public static Connection getConnection() {
        return conn;
    }
}
