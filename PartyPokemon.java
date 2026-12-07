public class PartyPokemon {
    private int id;
    private int parent_id;
    private int pokedex_number;
    private boolean is_shiny;
    private int team_slot;
    private String nickname;
    private String selected_ability_name;
    private Move[] moves = new Move[4]; // index = Move_Slot - 1, null = empty slot

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}

    public int getParentId() {return parent_id;}

    public void setParentId(int parent_id) {this.parent_id = parent_id;}

    public int getPokedexNumber() {return pokedex_number;}

    public void setPokedexNumber(int pokedex_number) {this.pokedex_number = pokedex_number;}

    public boolean getIsShiny() {return is_shiny;}

    public void setIsShiny(boolean is_shiny) {this.is_shiny = is_shiny;}

    public int getTeamSlot() {return team_slot;}

    public void setTeamSlot(int team_slot) {this.team_slot = team_slot;}

    public String getNickname() {return nickname;}

    public void setNickname(String nickname) {this.nickname = nickname;}

    public String getSelectedAbilityName() {return selected_ability_name;}

    public void setSelectedAbilityName(String selected_ability_name) {this.selected_ability_name = selected_ability_name;}

    public Move[] getMoves() {return moves;}

    public Move getMove(int slot) {return moves[slot - 1];}

    public void setMove(int slot, Move move) {moves[slot - 1] = move;}
}
