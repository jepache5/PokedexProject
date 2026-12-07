import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
                e.setDescription(rs.getString("Description"));
                e.setHeight(rs.getString("Height"));
                e.setWeight(rs.getInt("Weight"));
                e.setTypes(getTypes(rs.getInt("Pokedex_Number")));
                return e;
            }
        }
    }

    public PokedexEntry findByName(String name) throws SQLException {
        String sql = "SELECT Pokedex_Number, Species_Name, Description, Height, Weight, "
               + "Normal_Sprite, Shiny_Sprite, Is_Seen, Is_Caught "
               + "FROM POKEDEX_ENTRY WHERE Species_Name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                PokedexEntry e = new PokedexEntry();
                e.setNumber(rs.getInt("Pokedex_Number"));
                e.setName(rs.getString("Species_Name"));
                e.setNormalSprite(rs.getBytes("Normal_Sprite"));
                e.setShinySprite(rs.getBytes("Shiny_Sprite"));
                e.setSeen(rs.getBoolean("Is_Seen"));
                e.setCaught(rs.getBoolean("Is_Caught"));
                e.setDescription(rs.getString("Description"));
                e.setHeight(rs.getString("Height"));
                e.setWeight(rs.getInt("Weight"));
                e.setTypes(getTypes(rs.getInt("Pokedex_Number")));
                return e;
            }
        }
    }

    public List<String> getTypes(int number) throws SQLException {
        // Returned in alphabetical order
        String sql = "SELECT Type FROM POKEMON_TYPE WHERE Pokedex_Num = ? ORDER BY Type";
        List<String> types = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    types.add(rs.getString("Type"));
                }
            }
        }
        return types;
    }

    public List<Ability> getPossibleAbilities(int number) throws SQLException {
        // Returned in alphabetical order
        String sql = "SELECT Ability_Name FROM CAN_HAVE WHERE Pokedex_Number = ? ORDER BY Ability_Name";
        List<Ability> abilities = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ability ability = new Ability();
                    ability.setName(rs.getString("Ability_Name"));
                    abilities.add(ability);
                }
            }
        }
        return abilities;
    }

    public List<Move> getPossibleMoves(int number) throws SQLException {
        // Returned in alphabetical order
        String sql = "SELECT Move_Name, Move_Description, Move_Type, Power, Accuracy FROM CAN_LEARN WHERE Pokedex_Number = ? ORDER BY Move_Name";
        List<Move> moves = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Move move = new Move();
                    move.setName(rs.getString("Move_Name"));
                    move.setDescription(rs.getString("Move_Description"));
                    move.setType(rs.getString("Move_Type"));
                    move.setPower(rs.getObject("Power", Integer.class));
                    move.setAccuracy(rs.getObject("Accuracy", Integer.class));
                    moves.add(move);
                }
            }
        }
        return moves;
    }

    public void markSeen(int number) throws SQLException {
        String sql = "UPDATE POKEDEX_ENTRY SET Is_Seen = TRUE WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            ps.executeUpdate();
        }
    }

    public void markCaught(int number) throws SQLException {
        String sql = "UPDATE POKEDEX_ENTRY SET Is_Caught = TRUE WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            ps.executeUpdate();
        }
    }

    //included in case of mistaken clicks on caught, on catching a pokemon it is permanently caught even if released.
    public void markUncaught(int number) throws SQLException {
        String sql = "UPDATE POKEDEX_ENTRY SET Is_Caught = FALSE WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            ps.executeUpdate();
        }
    }

    public void markUnseen(int number) throws SQLException {
        String sql = "UPDATE POKEDEX_ENTRY SET Is_Seen = FALSE WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            ps.executeUpdate();
        }
    }


}
