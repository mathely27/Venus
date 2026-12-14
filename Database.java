import java.sql.*;
public class Database {
    static final String URL = "jdbc:mysql://localhost:3306/venus?allowPublicKeyRetrieval=true&useSSL=false";
    static final String USER = "root";
    static final String PASS = "7777";
    static Connection connect() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }
    static void init() {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS messages (id INT AUTO_INCREMENT PRIMARY KEY, text TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS memories (id INT AUTO_INCREMENT PRIMARY KEY, text TEXT)");
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
        }
    }
    static void save(String text) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("INSERT INTO messages(text) VALUES (?)")) {
            ps.setString(1, text);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
        }
    }
    static boolean remember(String text) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("INSERT INTO memories(text) VALUES (?)")) {
            ps.setString(1, text);
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
            return false;
        }
    }
    static String memories() {
        StringBuilder facts = new StringBuilder();
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT text FROM memories ORDER BY id")) {
            while (rs.next()) facts.append("- ").append(rs.getString("text")).append('\n');
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
        }
        return facts.toString();
    }
    static String lastMessages(int n) {
        String history = "";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT text FROM messages ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1, n);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                history = rs.getString("text") + ". " + history;
            }
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
        }
        return history;
    }
}
