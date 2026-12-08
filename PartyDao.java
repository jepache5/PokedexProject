import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PartyDao {

    private static final int MAX_PARTY_SIZE = 6;

    // Adds the pokemon to the first open team slot in the trainer's party along with its moves.
    public void addPartyMember(Trainer trainer, PartyPokemon pokemon) throws SQLException {
        // Require at least one move before starting the transaction.
    int moveCount = 0;

    for (int slot = 1; slot <= 4; slot++) {
        if (pokemon.getMove(slot) != null) {
            moveCount++;
        }
    }

    if (moveCount == 0) {
        throw new SQLException(
                "A party Pokémon must know at least one move.");
    }
        DatabaseConnection.inTransaction(conn -> {
            lockTrainer(conn, trainer.getId());
            checkCaught(conn, pokemon.getPokedexNumber());

            // find the next pokemon id and the first open team slot for this trainer
            int nextId = 1;
            boolean[] slotTaken = new boolean[MAX_PARTY_SIZE + 1];
            String partySql = "SELECT Party_Pokemon_ID, Team_Slot FROM PARTYPOKEMON WHERE Parent_Trainer_ID = ?";
            try (PreparedStatement ps = conn.prepareStatement(partySql)) {
                ps.setInt(1, trainer.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        nextId = Math.max(nextId, rs.getInt("Party_Pokemon_ID") + 1);
                        slotTaken[rs.getInt("Team_Slot")] = true;
                    }
                }
            }

            int openSlot = -1;
            for (int slot = 1; slot <= MAX_PARTY_SIZE; slot++) {
                if (!slotTaken[slot]) {
                    openSlot = slot;
                    break;
                }
            }
            if (openSlot == -1) {
                throw new SQLException("Trainer " + trainer.getId() + "'s party is already full");
            }

            pokemon.setParentId(trainer.getId());
            pokemon.setId(nextId);
            pokemon.setTeamSlot(openSlot);

            String insertSql = "INSERT INTO PARTYPOKEMON (Parent_Trainer_ID, Party_Pokemon_ID, PDex_Num, Is_Shiny, "
                    + "Team_Slot, Nickname, Selected_Ability_Name) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, pokemon.getParentId());
                ps.setInt(2, pokemon.getId());
                ps.setInt(3, pokemon.getPokedexNumber());
                ps.setBoolean(4, pokemon.getIsShiny());
                ps.setInt(5, pokemon.getTeamSlot());
                ps.setString(6, pokemon.getNickname());
                ps.setString(7, pokemon.getSelectedAbilityName());
                ps.executeUpdate();
            }

            insertMoves(conn, pokemon);
            return null;
        });
    }

    // Locks the trainer's row until the transaction ends so two adds for the same trainer can't pick the same id or team slot. Also checks that the trainer exists
    private void lockTrainer(Connection conn, int trainerId) throws SQLException {
        String sql = "SELECT Trainer_ID FROM TRAINER WHERE Trainer_ID = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No trainer with id " + trainerId);
                }
            }
        }
    }

    // Writes each non-empty move slot to the KNOWS table.
    private void insertMoves(Connection conn, PartyPokemon pokemon) throws SQLException {
        String sql = "INSERT INTO KNOWS (Move_Name, Parent_ID, Pokemon_ID, Move_Slot) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int slot = 1; slot <= 4; slot++) {
                Move move = pokemon.getMove(slot);
                if (move == null) {
                    continue;
                }
                checkLearnable(conn, pokemon.getPokedexNumber(), move.getName());
                ps.setString(1, move.getName());
                ps.setInt(2, pokemon.getParentId());
                ps.setInt(3, pokemon.getId());
                ps.setInt(4, slot);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // Puts the move in the given slot (1-4), replacing whatever was there. Fails if the pokemon already knows this move in a different slot
    public void setMove(PartyPokemon pokemon, int slot, Move move) throws SQLException {
        checkMoveSlot(slot);
        DatabaseConnection.inTransaction(conn -> {
            checkLearnable(conn, pokemon.getPokedexNumber(), move.getName());
            deleteMove(conn, pokemon, slot);
            String sql = "INSERT INTO KNOWS (Move_Name, Parent_ID, Pokemon_ID, Move_Slot) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, move.getName());
                ps.setInt(2, pokemon.getParentId());
                ps.setInt(3, pokemon.getId());
                ps.setInt(4, slot);
                ps.executeUpdate();
            }
            return null;
        });
        pokemon.setMove(slot, move);
    }

    public void removeMove(PartyPokemon pokemon, int slot) throws SQLException {
    checkMoveSlot(slot);
    DatabaseConnection.inTransaction(conn -> {
        // Lock this party member while checking and removing moves.
        String lockSql =
                "SELECT Party_Pokemon_ID FROM PARTYPOKEMON "
              + "WHERE Parent_Trainer_ID = ? AND Party_Pokemon_ID = ? "
              + "FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
            ps.setInt(1, pokemon.getParentId());
            ps.setInt(2, pokemon.getId());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "This Pokémon is no longer in the party.");
                }
            }
        }

        int moveCount = 0;
        boolean selectedSlotOccupied = false;

        String movesSql =
                "SELECT Move_Slot FROM KNOWS "
              + "WHERE Parent_ID = ? AND Pokemon_ID = ? "
              + "FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(movesSql)) {
            ps.setInt(1, pokemon.getParentId());
            ps.setInt(2, pokemon.getId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    moveCount++;

                    if (rs.getInt("Move_Slot") == slot) {
                        selectedSlotOccupied = true;
                    }
                }
            }
        }
        if (!selectedSlotOccupied) {
            return null;
        }

        if (moveCount <= 1) {
            throw new SQLException(
                    "A party Pokémon must keep at least one move. "
                  + "Replace this move instead.");
        }

        deleteMove(conn, pokemon, slot);
        return null;
    });
    pokemon.setMove(slot, null);
}

    // Changes the pokemon's ability. The database rejects abilities its species can't have
    public void changeAbility(PartyPokemon pokemon, String abilityName) throws SQLException {
        String sql = "UPDATE PARTYPOKEMON SET Selected_Ability_Name = ? WHERE Parent_Trainer_ID = ? AND Party_Pokemon_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, abilityName);
            ps.setInt(2, pokemon.getParentId());
            ps.setInt(3, pokemon.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Party pokemon " + pokemon.getId() + " of trainer " + pokemon.getParentId() + " is not saved");
            }
        }
        pokemon.setSelectedAbilityName(abilityName);
    }

    //edit nickname, shiny and team slot
    public void updatePartyMember(PartyPokemon pokemon) throws SQLException
    {
        String sql = "UPDATE PARTYPOKEMON SET Nickname = ?, Is_Shiny = ?, Team_Slot = ? WHERE Parent_Trainer_ID = ? AND Party_Pokemon_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, pokemon.getNickname());
            ps.setBoolean(2, pokemon.getIsShiny());
            ps.setInt(3, pokemon.getTeamSlot());
            ps.setInt(4, pokemon.getParentId());
            ps.setInt(5, pokemon.getId());
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("That party pokemon doesn't exist");
            }
        }
    }

    //take it out of the party, its moves in KNOWS cascade
    public void removePartyMember(PartyPokemon pokemon) throws SQLException
    {
        String sql = "DELETE FROM PARTYPOKEMON WHERE Parent_Trainer_ID = ? AND Party_Pokemon_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, pokemon.getParentId());
            ps.setInt(2, pokemon.getId());
            if (ps.executeUpdate() == 0)
            {
                throw new SQLException("That party pokemon doesn't exist");
            }
        }
    }

    //has to be caught before it can go in the party
    private void checkCaught(Connection conn, int pokedexNumber) throws SQLException
    {
        String sql = "SELECT Is_Caught FROM POKEDEX_ENTRY WHERE Pokedex_Number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, pokedexNumber);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next() || !rs.getBoolean("Is_Caught"))
                {
                    throw new SQLException("Pokemon #" + pokedexNumber + " hasn't been caught");
                }
            }
        }
    }

    //KNOWS only has a fk to MOVE so check CAN_LEARN here
    private void checkLearnable(Connection conn, int pokedexNumber, String moveName) throws SQLException
    {
        String sql = "SELECT * FROM CAN_LEARN WHERE Pokedex_Number = ? AND Move_Name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, pokedexNumber);
            ps.setString(2, moveName);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next())
                {
                    throw new SQLException("Pokemon #" + pokedexNumber + " can't learn " + moveName);
                }
            }
        }
    }

    private void deleteMove(Connection conn, PartyPokemon pokemon, int slot) throws SQLException {
        String sql = "DELETE FROM KNOWS WHERE Parent_ID = ? AND Pokemon_ID = ? AND Move_Slot = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pokemon.getParentId());
            ps.setInt(2, pokemon.getId());
            ps.setInt(3, slot);
            ps.executeUpdate();
        }
    }

    private void checkMoveSlot(int slot) {
        if (slot < 1 || slot > 4) {
            throw new IllegalArgumentException("Move slot must be 1-4, got " + slot);
        }
    }

    public List<PartyPokemon> getParty(int trainerId) throws SQLException {
        String sql = "SELECT Parent_Trainer_ID, Party_Pokemon_ID, PDex_Num, Is_Shiny, Team_Slot, "
                   + "Nickname, Selected_Ability_Name "
                   + "FROM PARTYPOKEMON WHERE Parent_Trainer_ID = ? ORDER BY Team_Slot";
        List<PartyPokemon> party = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, trainerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        PartyPokemon p = new PartyPokemon();
                        p.setParentId(rs.getInt("Parent_Trainer_ID"));
                        p.setId(rs.getInt("Party_Pokemon_ID"));
                        p.setPokedexNumber(rs.getInt("PDex_Num"));
                        p.setIsShiny(rs.getBoolean("Is_Shiny"));
                        p.setTeamSlot(rs.getInt("Team_Slot"));
                        p.setNickname(rs.getString("Nickname"));
                        p.setSelectedAbilityName(rs.getString("Selected_Ability_Name"));
                        party.add(p);
                    }
                }
            }
            for (PartyPokemon p : party) {
                loadKnownMoves(conn, p);
            }
        }
        return party;
    }

    // Fills the pokemon's move slots with full move details
    private void loadKnownMoves(Connection conn, PartyPokemon pokemon) throws SQLException {
        String sql = "SELECT K.Move_Slot, M.Move_Name, M.Move_Description, M.Move_Type, M.Power, M.Accuracy "
                   + "FROM KNOWS AS K, MOVE AS M "
                   + "WHERE K.Move_Name = M.Move_Name AND K.Parent_ID = ? AND K.Pokemon_ID = ? "
                   + "ORDER BY K.Move_Slot";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pokemon.getParentId());
            ps.setInt(2, pokemon.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pokemon.setMove(rs.getInt("Move_Slot"), mapMove(rs));
                }
            }
        }
    }

    // Moves this pokemon's species can learn that it doesn't already know
    public List<Move> getStillLearnableMoves(PartyPokemon pokemon) throws SQLException {
        String sql = "SELECT M.Move_Name, M.Move_Description, M.Move_Type, M.Power, M.Accuracy "
                   + "FROM CAN_LEARN AS C, MOVE AS M "
                   + "WHERE C.Move_Name = M.Move_Name AND C.Pokedex_Number = ? "
                   + "AND M.Move_Name NOT IN "
                   + "(SELECT Move_Name FROM KNOWS WHERE Parent_ID = ? AND Pokemon_ID = ?) "
                   + "ORDER BY M.Move_Name";
        List<Move> moves = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pokemon.getPokedexNumber());
            ps.setInt(2, pokemon.getParentId());
            ps.setInt(3, pokemon.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    moves.add(mapMove(rs));
                }
            }
        }
        return moves;
    }

    private Move mapMove(ResultSet rs) throws SQLException {
        Move m = new Move();
        m.setName(rs.getString("Move_Name"));
        m.setDescription(rs.getString("Move_Description"));
        m.setType(rs.getString("Move_Type"));
        m.setPower(rs.getObject("Power", Integer.class));
        m.setAccuracy(rs.getObject("Accuracy", Integer.class));
        return m;
    }
}
