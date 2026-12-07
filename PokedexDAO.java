import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PokedexDAO {

    public PokedexEntry findByNumber(int number) throws SQLException {
    String sql = "SELECT Pokedex_Number, Species_Name, Description, Height, Weight, "
               + "Normal_Sprite, Shiny_Sprite, Is_Seen, Is_Caught "
               + "FROM POKEDEX_ENTRY WHERE Pokedex_Number = ?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, number);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            PokedexEntry e = new PokedexEntry();
            e.setNumber(rs.getInt("Pokedex_Number"));
            e.setName(rs.getString("Species_Name"));
            e.setNormalSprite(rs.getBytes("Normal_Sprite"));
            e.setShinySprite(rs.getBytes("Shiny_Sprite"));
            e.setSeen(rs.getBoolean("Is_Seen"));
            e.setCaught(rs.getBoolean("Is_Caught"));
            return e;
        }
    }
}
}
