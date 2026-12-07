import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TrainerDAO {

    public void createTrainer(int id, String name) throws SQLException {
        String sql = "INSERT INTO TRAINER (Trainer_ID, Trainer_Name) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.executeUpdate();
        }
    }

    public Trainer getTrainer(int id) throws SQLException {
        String sql = "SELECT * FROM TRAINER WHERE Trainer_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Trainer(rs.getInt("Trainer_ID"), rs.getString("Trainer_Name"));
                }
            }
        }
        return null;
    }

}
