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
        String sql = "SELECT M.Move_Name, M.Move_Description, M.Move_Type, M.Power, M.Accuracy FROM CAN_LEARN AS C, MOVE AS M "
                   + "WHERE C.Move_Name = M.Move_Name AND C.Pokedex_Number = ? ORDER BY M.Move_Name";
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
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("No pokemon #" + number);
            }
        }
    }

    public void markCaught(int number) throws SQLException {
        String sql =
        "UPDATE POKEDEX_ENTRY "
      + "SET Is_Seen = TRUE, Is_Caught = TRUE "
      + "WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("No pokemon #" + number);
            }
        }
    }

    //included in case of mistaken clicks on caught, on catching a pokemon it is permanently caught even if released.
    public void markUncaught(int number) throws SQLException {
        //cant uncatch it while its in a party
        String partySql = "SELECT * FROM PARTYPOKEMON WHERE PDex_Num = ?";
        String sql = "UPDATE POKEDEX_ENTRY SET Is_Caught = FALSE WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement check = conn.prepareStatement(partySql);
            PreparedStatement ps = conn.prepareStatement(sql)) {
            check.setInt(1, number);
            try (ResultSet rs = check.executeQuery())
            {
                if (rs.next())
                {
                    throw new SQLException("Pokemon #" + number + " is in a party, remove it first");
                }
            }
            ps.setInt(1, number);
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("No pokemon #" + number);
            }
        }
    }

    public void markUnseen(int number) throws SQLException {
        String sql = "UPDATE POKEDEX_ENTRY SET Is_Seen = FALSE WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("No pokemon #" + number);
            }
        }
    }

    //admin stuff

    //add a new pokemon with its types, abilities and moves
    public void addEntry(PokedexEntry entry, List<String> abilities, List<String> moves) throws SQLException
    {
        DatabaseConnection.inTransaction(conn -> {
            String sql = "INSERT INTO POKEDEX_ENTRY (Pokedex_Number, Species_Name, Is_Seen, Is_Caught, Description, "
                       + "Height, Weight, Normal_Sprite, Shiny_Sprite) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql))
            {
                ps.setInt(1, entry.getNumber());
                ps.setString(2, entry.getName());
                ps.setBoolean(3, entry.isSeen());
                ps.setBoolean(4, entry.isCaught());
                ps.setString(5, entry.getDescription());
                ps.setString(6, entry.getHeight());
                ps.setInt(7, entry.getWeight());
                ps.setBytes(8, entry.getNormalSprite());
                ps.setBytes(9, entry.getShinySprite());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO POKEMON_TYPE (Pokedex_Num, Type) VALUES (?, ?)"))
            {
                for (String type : entry.getTypes())
                {
                    ps.setInt(1, entry.getNumber());
                    ps.setString(2, type);
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO CAN_HAVE (Pokedex_Number, Ability_Name) VALUES (?, ?)"))
            {
                for (String ability : abilities)
                {
                    ps.setInt(1, entry.getNumber());
                    ps.setString(2, ability);
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO CAN_LEARN (Pokedex_Number, Move_Name) VALUES (?, ?)"))
            {
                for (String move : moves)
                {
                    ps.setInt(1, entry.getNumber());
                    ps.setString(2, move);
                    ps.executeUpdate();
                }
            }
            return null;
        });
    }

    //edit a pokemon (seen and caught use the mark methods)
    public void updateEntry(PokedexEntry entry) throws SQLException
    {
        String sql = "UPDATE POKEDEX_ENTRY SET Species_Name = ?, Description = ?, Height = ?, Weight = ?, "
                   + "Normal_Sprite = ?, Shiny_Sprite = ? WHERE Pokedex_Number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, entry.getName());
            ps.setString(2, entry.getDescription());
            ps.setString(3, entry.getHeight());
            ps.setInt(4, entry.getWeight());
            ps.setBytes(5, entry.getNormalSprite());
            ps.setBytes(6, entry.getShinySprite());
            ps.setInt(7, entry.getNumber());
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("No pokemon #" + entry.getNumber());
            }
        }
    }

    //delete party rows first since PARTYPOKEMON -> CAN_HAVE doesnt cascade
    //the other tables cascade from POKEDEX_ENTRY
    public void deleteEntry(int number) throws SQLException
    {
        DatabaseConnection.inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM PARTYPOKEMON WHERE PDex_Num = ?"))
            {
                ps.setInt(1, number);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM POKEDEX_ENTRY WHERE Pokedex_Number = ?"))
            {
                ps.setInt(1, number);
                if (ps.executeUpdate() == 0)
                {
                    throw new SQLException("No pokemon #" + number);
                }
            }
            return null;
        });
    }
}
