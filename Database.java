import java.sql.*;
public class Database {
    private static final String MYSQL_URL =
            "jdbc:mysql://localhost:3306/neonword?createDatabaseIfNotExist=true"
            + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASSWORD = "YOUR_DB_PASSWORD";
    private static final String[] STARTER_WORDS = loadWords();
    private static String[] loadWords() {
        try {
            return java.nio.file.Files.readAllLines(java.nio.file.Paths.get("wordle_words.txt"))
                    .stream().map(String::trim).filter(s -> s.length() == 5)
                    .toArray(String[]::new);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Could not read wordle_words.txt: " + e.getMessage(), e);
        }
    }
    private Connection conn;
    public Database() {
        try {
            conn = DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
            createTables();
            seedWords();
        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }
    private void createTables() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS words (word VARCHAR(5) PRIMARY KEY)");
            st.execute("CREATE TABLE IF NOT EXISTS games ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "word VARCHAR(5), won INT, guesses INT, "
                    + "played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        }
    }
    private void seedWords() throws SQLException {
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT IGNORE INTO words(word) VALUES (?)")) {
            for (String w : STARTER_WORDS) {
                ps.setString(1, w);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } finally {
            conn.setAutoCommit(true);
        }
    }
    public String getRandomWord() {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT word FROM words ORDER BY RAND() LIMIT 1")) {
            return rs.next() ? rs.getString(1) : "APPLE";
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public boolean isValidWord(String word) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM words WHERE word = ?")) {
            ps.setString(1, word);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void saveGame(String word, boolean won, int guesses) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO games(word, won, guesses) VALUES (?, ?, ?)")) {
            ps.setString(1, word);
            ps.setInt(2, won ? 1 : 0);
            ps.setInt(3, guesses);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public int[] getStats() {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*), COALESCE(SUM(won), 0) FROM games")) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2)};
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void resetStats() {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("TRUNCATE TABLE games"); 
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}