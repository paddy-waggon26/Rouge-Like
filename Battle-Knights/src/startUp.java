import java.util.Scanner;
import java.sql.*;

public class startUp {

    public static void main_menu() {
        Scanner scanner = new Scanner(System.in);
        String input;
        do {
            System.out.println("BATTLE KNIGHTS");
            System.out.println("Select option:");
            System.out.println("1. Sign up");
            System.out.println("2. Log in");
            System.out.println("3. Scoreboard");
            System.out.println("4. Quit");
            input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> sign_up(scanner);
                case "2" -> {
                    String currentUser = log_in(scanner);
                    if (currentUser != null && userMenu(scanner, currentUser)) {
                        input = "4";  // ends the main menu loop too
                    }
                }
                case "3" -> scoreboard();
                case "4" -> System.out.println("Goodbye");
                default -> System.out.println("Invalid input, try again");
             }
        } while (!input.equals("4"));
    }

    private static boolean userMenu(Scanner scanner, String currentUser) {
        while (true) {
            System.out.println("BATTLE KNIGHTS - " + currentUser);
            System.out.println("1. Start game");
            System.out.println("2. Load game");
            System.out.println("3. Scoreboard");
            System.out.println("4. Log out");
            System.out.println("5. Quit");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> System.out.println("Start game not connected yet.");
                case "2" -> System.out.println("Load game not built yet.");
                case "3" -> scoreboard();
                case "4" -> {
                    System.out.println("Logged out.");
                    return false;
                }
                case "5" -> {
                    System.out.println("Goodbye!");
                    return true;
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    public static void sign_up(Scanner scanner){
        System.out.println("SIGN UP");
        System.out.println("Enter 'x' to exit");

        String userName;
        String password;

        while(true) {
            System.out.println("Enter username");
            userName = scanner.nextLine().trim();
            if (userName.equals("x")) {return;}

            System.out.println("Enter password");
            password = scanner.nextLine().trim();
            if (password.equals("x")) {return;}

            if (userName.isEmpty() || password.isEmpty()) {
                System.out.println("username or password cannot be left blank");
                continue;
            }

            if (saveUser(userName, password)) {
                System.out.println("Account created!");
                return;
            }
        }
    }

    private static boolean saveUser(String userName, String passwordHash) {
        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";

        try (Connection conn = sqlConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userName);
            stmt.setString(2, passwordHash);
            stmt.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("That username is taken.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return false;
    }

    public static String log_in(Scanner scanner){
        System.out.println("LOG IN");
        System.out.println("Enter 'x' to exit");

        String userName;
        String password;

        while(true) {
            System.out.println("Enter username");
            userName = scanner.nextLine().trim();
            if (userName.equals("x")) {return null;}

            System.out.println("Enter password");
            password = scanner.nextLine().trim();
            if (password.equals("x")) {return null;}

            if (userName.isEmpty() || password.isEmpty()) {
                System.out.println("username or password cannot be left blank");
                continue;
            }


            if (checkUser(userName, password)) {
                System.out.println("Welcome, " + userName);
                return userName;
            }
            System.out.println("Incorrect username or password");
        }
    }

    private static boolean checkUser(String userName, String password) {
        String sql = "SELECT password_hash FROM users WHERE username = ?";

        try (Connection conn = sqlConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userName);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getString("password_hash").equals(password);
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

    public static void scoreboard(){

        String sql = "SELECT username, high_score FROM users "
                + "WHERE high_score > 0 "
                + "ORDER BY high_score DESC, username LIMIT 10";

        try (Connection conn = sqlConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("SCOREBOARD");
            System.out.println("TOP 10 SCORES");
            int rank = 1;
            while (rs.next()) {
                System.out.printf("%2d. %-20s %d%n",
                        rank++, rs.getString("username"), rs.getInt("high_score"));
            }
            if (rank == 1) {
                System.out.println("No scores yet.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

    }


}
