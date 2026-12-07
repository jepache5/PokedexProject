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
    
}
