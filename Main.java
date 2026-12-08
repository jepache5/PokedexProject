import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.Arrays;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        int choice = 0;
        Scanner  input = new Scanner(System.in);

        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connected to PokeTracker successfully!");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }

        while (choice != 10) {
            System.out.println("========== KANTODEX ==========");
            displayMenu();

            System.out.print("Enter your choice: ");
            choice = input.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Pokémon number: ");
                    int number = input.nextInt();

                    PokedexDAO pokedex = new PokedexDAO();

                    try {
                        PokedexEntry pokemon = pokedex.findByNumber(number);

                        if (pokemon != null) {
                            System.out.println("Pokédex #: " + pokemon.getNumber());
                            System.out.println("Name: " + pokemon.getName());
                            printDetails(pokemon);
                            displaySprites(pokemon);
                        } else {
                            System.out.println("Pokémon not found.");
                        }
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                case 2:
                    input.nextLine(); // Clear leftover newline
                    System.out.print("Enter Pokémon name: ");
                    String name = input.nextLine();

                    pokedex = new PokedexDAO();

                    try {
                        PokedexEntry pokemon = pokedex.findByName(name);

                        if (pokemon != null) {
                            System.out.println("Pokédex #: " + pokemon.getNumber());
                            System.out.println("Name: " + pokemon.getName());
                            printDetails(pokemon);
                            displaySprites(pokemon);
                        }
                        else {
                            System.out.println("Pokémon not found.");
                        }
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                case 3:
                    System.out.print("Enter Pokémon number to mark as seen: ");
                    number = input.nextInt();

                    pokedex = new PokedexDAO();

                    try {
                        PokedexEntry pokemon = pokedex.findByNumber(number);

                        if (pokemon != null) {
                            pokedex.markSeen(number);
                            System.out.println(pokemon.getName() + " marked as seen!");
                        } else {
                            System.out.println("Pokémon not found.");
                        }
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                case 4:
                    System.out.print("Enter Pokémon number to mark as caught: ");
                    number = input.nextInt();

                    pokedex = new PokedexDAO();

                    try {
                        PokedexEntry pokemon = pokedex.findByNumber(number);

                        if (pokemon != null) {
                            pokedex.markCaught(number);
                            System.out.println(pokemon.getName() + " marked as caught!");
                        } else {
                            System.out.println("Pokémon not found.");
                        }
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                case 5:
                    System.out.print("Enter Trainer ID: ");
                    int trainerId = input.nextInt();

                    input.nextLine(); // Clear leftover newline

                    System.out.print("Enter Trainer Name: ");
                    String trainerName = input.nextLine();

                    TrainerDAO trainerDAO = new TrainerDAO();

                    try {
                        trainerDAO.createTrainer(trainerId, trainerName);
                        System.out.println("Trainer " + trainerName + " created successfully!");
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                case 6:
                    System.out.print("Enter Trainer ID: ");
                    trainerId = input.nextInt();

                    trainerDAO = new TrainerDAO();

                    try {
                        Trainer trainer =  trainerDAO.getTrainer(trainerId);

                        if (trainer != null) {
                            System.out.println("Trainer ID: " + trainer.getId());
                            System.out.println("Trainer Name: " + trainer.getName());
                        } else {
                            System.out.println("Trainer not found.");
                        }
                    } catch(SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                case 7:
                    manageParty(input);
                    break;
                case 8:
                    System.out.print("Enter Pokémon number to mark as uncaught: ");
                    number = input.nextInt();

                    pokedex = new PokedexDAO();

                    try {
                        PokedexEntry pokemon = pokedex.findByNumber(number);

                        if (pokemon != null) {
                            pokedex.markUncaught(number);
                            System.out.println(pokemon.getName() + " marked as uncaught!");
                        } else {
                            System.out.println("Pokémon not found.");
                        }

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;
                case 9:
                    manageAdmin(input);
                    break;
                case 10:
                    System.out.println("Exiting KantoDex...");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        input.close();
    }

    public static void displayMenu() {
        System.out.println("1. Search Pokémon by Number");
        System.out.println("2. Search Pokémon by Name");
        System.out.println("3. Mark Pokémon as Seen");
        System.out.println("4. Mark Pokémon as Caught");
        System.out.println("5. Create Trainer");
        System.out.println("6. View Trainer");
        System.out.println("7. Manage Pokémon Party");
        System.out.println("8. Mark Pokémon as Uncaught");
        System.out.println("9. Admin Management");
        System.out.println("10. Exit");
    }

    public static void displayPartyMenu() {
        System.out.println("===== POKÉMON PARTY MANAGEMENT =====");
        System.out.println("1. View Pokémon Party");
        System.out.println("2. Add Pokémon to Party");
        System.out.println("3. Change Pokémon Ability");
        System.out.println("4. Manage Pokémon Moves");
        System.out.println("5. Edit Party Pokémon");
        System.out.println("6. Remove Pokémon from Party");
        System.out.println("7. Return to Main Menu");
    }

    public static void displayAdminMenu() {
        System.out.println("===== ADMIN MANAGEMENT =====");
        System.out.println("1. Add Pokémon Entry");
        System.out.println("2. Edit Pokémon Entry");
        System.out.println("3. Delete Pokémon Entry");
        System.out.println("4. Return to Main Menu");
    }

    public static void manageParty(Scanner input) {
        int partyChoice = 0;

        while (partyChoice != 7) {
            displayPartyMenu();

            System.out.print("Enter your choice: ");
            partyChoice = input.nextInt();

            switch (partyChoice) {
                case 1:
                    System.out.print("Enter Trainer ID: ");
                    int trainerId = input.nextInt();

                    PartyDao partyDao = new PartyDao();

                    try {
                        List<PartyPokemon> party = partyDao.getParty(trainerId);

                        if (party.isEmpty()) {
                            System.out.println("No Pokémon currently in this trainer's party.");
                        } else {
                            for (PartyPokemon pokemon : party) {
                                System.out.println("Team Slot: " + pokemon.getTeamSlot());
                                System.out.println("Pokédex #: " + pokemon.getPokedexNumber());
                                System.out.println("Nickname: " + pokemon.getNickname());
                                System.out.println("--------------------");
                            }
                        }
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;

                                case 2:
                    input.nextLine();

                    int addTrainerId;

                    while (true) {
                        System.out.print("Enter Trainer ID: ");

                        try {
                            addTrainerId =
                                    Integer.parseInt(input.nextLine().trim());

                            if (addTrainerId > 0) {
                                break;
                            }
                        } catch (NumberFormatException e) {
                            // Print the message below and ask again.
                        }

                        System.out.println("Enter a positive whole number.");
                    }

                    int pokedexNumber;

                    while (true) {
                        System.out.print("Enter Pokédex number (1-151): ");

                        try {
                            pokedexNumber =
                                    Integer.parseInt(input.nextLine().trim());

                            if (pokedexNumber >= 1 && pokedexNumber <= 151) {
                                break;
                            }
                        } catch (NumberFormatException e) {
                            // Print the message below and ask again.
                        }

                        System.out.println("Enter a whole number from 1 to 151.");
                    }

                    TrainerDAO trainerDAO = new TrainerDAO();
                    PokedexDAO pokedexDAO = new PokedexDAO();
                    PartyDao addPartyDao = new PartyDao();

                    try {
                        Trainer trainer = trainerDAO.getTrainer(addTrainerId);
                        PokedexEntry entry =
                                pokedexDAO.findByNumber(pokedexNumber);

                        if (trainer == null) {
                            System.out.println("Trainer not found.");
                            break;
                        }

                        if (entry == null) {
                            System.out.println("Pokémon not found.");
                            break;
                        }

                        if (!entry.isCaught()) {
                            System.out.println(
                                    "Mark this Pokémon as caught before "
                                    + "adding it to a party.");
                            break;
                        }

                        List<Ability> abilities =
                                pokedexDAO.getPossibleAbilities(pokedexNumber);

                        List<Move> availableMoves =
                                new java.util.ArrayList<>(
                                        pokedexDAO.getPossibleMoves(
                                                pokedexNumber));

                        if (abilities.isEmpty() || availableMoves.isEmpty()) {
                            System.out.println(
                                    "This Pokémon needs configured abilities "
                                    + "and moves. Make sure the full seed "
                                    + "data is loaded.");
                            break;
                        }

                        String nickname;

                        while (true) {
                            System.out.print(
                                    "Enter nickname (blank uses species name): ");

                            nickname = input.nextLine().trim();

                            if (nickname.isBlank()) {
                                nickname = entry.getName();
                            }

                            if (nickname.codePointCount(
                                    0, nickname.length()) <= 16) {
                                break;
                            }

                            System.out.println(
                                    "The nickname must be 16 characters or fewer.");
                        }

                        boolean isShiny;

                        while (true) {
                            System.out.print("Is the Pokémon shiny? (y/n): ");
                            String shinyChoice = input.nextLine().trim();

                            if (shinyChoice.equalsIgnoreCase("y")) {
                                isShiny = true;
                                break;
                            }

                            if (shinyChoice.equalsIgnoreCase("n")) {
                                isShiny = false;
                                break;
                            }

                            System.out.println("Enter y or n.");
                        }

                        System.out.println("Available Abilities:");

                        for (int i = 0; i < abilities.size(); i++) {
                            System.out.println(
                                    (i + 1) + ". "
                                    + abilities.get(i).getName());
                        }

                        int abilityChoice;

                        while (true) {
                            System.out.print("Select an ability: ");

                            try {
                                abilityChoice =
                                        Integer.parseInt(
                                                input.nextLine().trim());

                                if (abilityChoice >= 1
                                        && abilityChoice <= abilities.size()) {
                                    break;
                                }
                            } catch (NumberFormatException e) {
                                // Print the message below and ask again.
                            }

                            System.out.println(
                                    "Enter a number from 1 to "
                                    + abilities.size() + ".");
                        }

                        PartyPokemon pokemon = new PartyPokemon();

                        pokemon.setPokedexNumber(pokedexNumber);
                        pokemon.setNickname(nickname);
                        pokemon.setIsShiny(isShiny);
                        pokemon.setSelectedAbilityName(
                                abilities.get(abilityChoice - 1).getName());

                        int maxMoves = Math.min(4, availableMoves.size());
                        int moveCount;

                        while (true) {
                            System.out.print(
                                    "How many moves should this Pokémon know? "
                                    + "(1-" + maxMoves + "): ");

                            try {
                                moveCount =
                                        Integer.parseInt(
                                                input.nextLine().trim());

                                if (moveCount >= 1 && moveCount <= maxMoves) {
                                    break;
                                }
                            } catch (NumberFormatException e) {
                                // Print the message below and ask again.
                            }

                            System.out.println(
                                    "Enter a number from 1 to " + maxMoves + ".");
                        }

                        for (int slot = 1; slot <= moveCount; slot++) {
                            System.out.println("\nAvailable Moves:");

                            for (int i = 0; i < availableMoves.size(); i++) {
                                System.out.println(
                                        (i + 1) + ". "
                                        + availableMoves.get(i).getName());
                            }

                            int moveChoice;

                            while (true) {
                                System.out.print(
                                        "Select a move for slot " + slot + ": ");

                                try {
                                    moveChoice =
                                            Integer.parseInt(
                                                    input.nextLine().trim());

                                    if (moveChoice >= 1
                                            && moveChoice
                                                    <= availableMoves.size()) {
                                        break;
                                    }
                                } catch (NumberFormatException e) {
                                    // Print the message below and ask again.
                                }

                                System.out.println(
                                        "Enter a number from 1 to "
                                        + availableMoves.size() + ".");
                            }

                            // Remove the choice to prevent duplicate moves.
                            Move selectedMove =
                                    availableMoves.remove(moveChoice - 1);

                            pokemon.setMove(slot, selectedMove);
                        }

                        // Save the Pokémon and its selected moves together.
                        addPartyDao.addPartyMember(trainer, pokemon);

                        System.out.println(
                                nickname + " added to party successfully!");

                    } catch (SQLException e) {
                        System.out.println(
                                "Database error: " + e.getMessage());

                    } catch (java.util.NoSuchElementException e) {
                        System.out.println("Input closed. Exiting.");
                        System.exit(0);
                    }

                    break;
                case 3:
                    System.out.print("Enter Trainer ID: ");
                    int abilityTrainerId = input.nextInt();

                    PartyDao abilityPartyDao = new PartyDao();
                    pokedexDAO = new PokedexDAO();

                    try {
                        List<PartyPokemon> party =
                                abilityPartyDao.getParty(abilityTrainerId);

                        if (party.isEmpty()) {
                            System.out.println("No Pokémon currently in this trainer's party.");
                            break;
                        }

                        for (PartyPokemon pokemon : party) {
                            System.out.println("Team Slot: " + pokemon.getTeamSlot());
                            System.out.println("Nickname: " + pokemon.getNickname());
                            System.out.println("Current Ability: "
                                    + pokemon.getSelectedAbilityName());
                            System.out.println("--------------------");
                        }

                        System.out.print("Select a team slot: ");
                        int selectedSlot = input.nextInt();

                        PartyPokemon selectedPokemon = null;

                        for (PartyPokemon pokemon : party) {
                            if (pokemon.getTeamSlot() == selectedSlot) {
                                selectedPokemon = pokemon;
                                break;
                            }
                        }

                        if (selectedPokemon == null) {
                            System.out.println("Invalid team slot.");
                            break;
                        }

                        List<Ability> abilities = pokedexDAO.getPossibleAbilities(
                                selectedPokemon.getPokedexNumber());

                        if (abilities.isEmpty()) {
                            System.out.println("No available abilities.");
                            break;
                        }

                        System.out.println("Available Abilities:");

                        for (int i = 0; i < abilities.size(); i++) {
                            System.out.println((i + 1) + ". "
                                    + abilities.get(i).getName());
                        }

                        System.out.print("Select a new ability: ");
                        int abilityChoice = input.nextInt();

                        if (abilityChoice < 1 || abilityChoice > abilities.size()) {
                            System.out.println("Invalid ability selection.");
                            break;
                        }

                        String abilityName =
                                abilities.get(abilityChoice - 1).getName();

                        abilityPartyDao.changeAbility(selectedPokemon, abilityName);

                        System.out.println("Ability changed to "
                                + abilityName + " successfully!");

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;
                case 4:
                    System.out.print("Enter Trainer ID: ");
                    int moveTrainerId = input.nextInt();

                    PartyDao movePartyDao = new PartyDao();

                    try {
                        List<PartyPokemon> party =
                                movePartyDao.getParty(moveTrainerId);

                        if (party.isEmpty()) {
                            System.out.println("No Pokémon currently in this trainer's party.");
                            break;
                        }

                        for (PartyPokemon pokemon : party) {
                            System.out.println("Team Slot: " + pokemon.getTeamSlot());
                            System.out.println("Nickname: " + pokemon.getNickname());
                            System.out.println("--------------------");
                        }

                        System.out.print("Select a team slot: ");
                        int selectedSlot = input.nextInt();

                        PartyPokemon selectedPokemon = null;

                        for (PartyPokemon pokemon : party) {
                            if (pokemon.getTeamSlot() == selectedSlot) {
                                selectedPokemon = pokemon;
                                break;
                            }
                        }

                        if (selectedPokemon == null) {
                            System.out.println("Invalid team slot.");
                            break;
                        }

                        System.out.println("Current Moves:");

                        for (int slot = 1; slot <= 4; slot++) {
                            Move move = selectedPokemon.getMove(slot);

                            if (move == null) {
                                System.out.println(slot + ". Empty");
                            } else {
                                System.out.println(slot + ". " + move.getName());
                            }
                        }

                        System.out.println("1. Add or Replace Move");
                        System.out.println("2. Remove Move");
                        System.out.println("3. Cancel");

                        System.out.print("Enter your choice: ");
                        int moveAction = input.nextInt();

                        if (moveAction == 3) {
                            break;
                        }

                        if (moveAction != 1 && moveAction != 2) {
                            System.out.println("Invalid option.");
                            break;
                        }

                        System.out.print("Select a move slot (1-4): ");
                        int moveSlot = input.nextInt();

                        if (moveSlot < 1 || moveSlot > 4) {
                            System.out.println("Invalid move slot.");
                            break;
                        }

                        if (moveAction == 1) {
                            List<Move> learnableMoves =
                                    movePartyDao.getStillLearnableMoves(selectedPokemon);

                            if (learnableMoves.isEmpty()) {
                                System.out.println("No available moves.");
                                break;
                            }

                            System.out.println("Available Moves:");

                            for (int i = 0; i < learnableMoves.size(); i++) {
                                System.out.println((i + 1) + ". "
                                        + learnableMoves.get(i).getName());
                            }

                            System.out.print("Select a move: ");
                            int moveChoice = input.nextInt();

                            if (moveChoice < 1 || moveChoice > learnableMoves.size()) {
                                System.out.println("Invalid move selection.");
                                break;
                            }

                            Move selectedMove = learnableMoves.get(moveChoice - 1);

                            movePartyDao.setMove(
                                    selectedPokemon, moveSlot, selectedMove);

                            System.out.println(selectedMove.getName()
                                    + " assigned to move slot "
                                    + moveSlot + " successfully!");

                        } else if (moveAction == 2) {
                            movePartyDao.removeMove(selectedPokemon, moveSlot);

                            System.out.println("Move removed successfully!");
                        }

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;
                case 5:
                    System.out.print("Enter Trainer ID: ");
                    int editTrainerId = input.nextInt();

                    PartyDao editPartyDao = new PartyDao();

                    try {
                        List<PartyPokemon> party =
                                editPartyDao.getParty(editTrainerId);

                        if (party.isEmpty()) {
                            System.out.println("No Pokémon currently in this trainer's party.");
                            break;
                        }

                        for (PartyPokemon pokemon : party) {
                            System.out.println("Team Slot: " + pokemon.getTeamSlot());
                            System.out.println("Nickname: " + pokemon.getNickname());
                            System.out.println("Shiny: " + pokemon.getIsShiny());
                            System.out.println("--------------------");
                        }

                        System.out.print("Select a team slot: ");
                        int selectedSlot = input.nextInt();

                        PartyPokemon selectedPokemon = null;

                        for (PartyPokemon pokemon : party) {
                            if (pokemon.getTeamSlot() == selectedSlot) {
                                selectedPokemon = pokemon;
                                break;
                            }
                        }

                        if (selectedPokemon == null) {
                            System.out.println("Invalid team slot.");
                            break;
                        }

                        input.nextLine();

                        System.out.print("Enter new nickname: ");
                        String nickname = input.nextLine();

                        if (nickname.isBlank()) {
                            nickname = selectedPokemon.getNickname();
                        }

                        System.out.print("Is the Pokémon shiny? (y/n): ");
                        String shinyChoice = input.nextLine();

                        if (!shinyChoice.equalsIgnoreCase("y")
                                && !shinyChoice.equalsIgnoreCase("n")) {
                            System.out.println("Invalid shiny status.");
                            break;
                        }

                        boolean isShiny = shinyChoice.equalsIgnoreCase("y");

                        System.out.print("Enter new team slot (1-6): ");
                        int newSlot = input.nextInt();

                        if (newSlot < 1 || newSlot > 6) {
                            System.out.println("Invalid team slot.");
                            break;
                        }

                        boolean slotTaken = false;

                        for (PartyPokemon pokemon : party) {
                            if (pokemon != selectedPokemon
                                    && pokemon.getTeamSlot() == newSlot) {
                                slotTaken = true;
                                break;
                            }
                        }

                        if (slotTaken) {
                            System.out.println("That team slot is already occupied.");
                            break;
                        }

                        selectedPokemon.setNickname(nickname);
                        selectedPokemon.setIsShiny(isShiny);
                        selectedPokemon.setTeamSlot(newSlot);

                        editPartyDao.updatePartyMember(selectedPokemon);

                        System.out.println("Party Pokémon updated successfully!");

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;

                case 6:
                    System.out.print("Enter Trainer ID: ");
                    int removeTrainerId = input.nextInt();

                    PartyDao removePartyDao = new PartyDao();

                    try {
                        List<PartyPokemon> party =
                                removePartyDao.getParty(removeTrainerId);

                        if (party.isEmpty()) {
                            System.out.println("No Pokémon currently in this trainer's party.");
                            break;
                        }

                        for (PartyPokemon pokemon : party) {
                            System.out.println("Team Slot: " + pokemon.getTeamSlot());
                            System.out.println("Nickname: " + pokemon.getNickname());
                            System.out.println("--------------------");
                        }

                        System.out.print("Select a team slot to remove: ");
                        int selectedSlot = input.nextInt();

                        PartyPokemon selectedPokemon = null;

                        for (PartyPokemon pokemon : party) {
                            if (pokemon.getTeamSlot() == selectedSlot) {
                                selectedPokemon = pokemon;
                                break;
                            }
                        }

                        if (selectedPokemon == null) {
                            System.out.println("Invalid team slot.");
                            break;
                        }

                        System.out.print("Remove "
                                + selectedPokemon.getNickname() + "? (y/n): ");

                        String confirmation = input.next();

                        if (confirmation.equalsIgnoreCase("y")) {
                            removePartyDao.removePartyMember(selectedPokemon);

                            System.out.println("Pokémon removed from party successfully!");
                        } else {
                            System.out.println("Removal cancelled.");
                        }

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;
                case 7:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    public static void manageAdmin(Scanner input) {
        int adminChoice = 0;

        while (adminChoice != 4) {
            displayAdminMenu();

            System.out.print("Enter your choice: ");
            adminChoice = input.nextInt();

            switch (adminChoice) {
                case 1:
                    PokedexDAO adminDao = new PokedexDAO();

                    try {
                        PokedexEntry entry = new PokedexEntry();

                        System.out.print("Enter Pokédex number: ");
                        entry.setNumber(input.nextInt());

                        input.nextLine();

                        System.out.print("Enter Pokémon name: ");
                        entry.setName(input.nextLine());

                        System.out.print("Enter description: ");
                        entry.setDescription(input.nextLine());

                        System.out.print("Enter height: ");
                        entry.setHeight(input.nextLine());

                        System.out.print("Enter weight: ");
                        entry.setWeight(input.nextInt());

                        input.nextLine();

                        System.out.print("Enter types (comma separated): ");
                        entry.setTypes(parseList(input.nextLine()));

                        System.out.print("Enter abilities (comma separated): ");
                        List<String> abilities = parseList(input.nextLine());

                        System.out.print("Enter moves (comma separated): ");
                        List<String> moves = parseList(input.nextLine());

                        System.out.print("Enter normal sprite path (optional): ");
                        String normalPath = input.nextLine();

                        System.out.print("Enter shiny sprite path (optional): ");
                        String shinyPath = input.nextLine();

                        entry.setNormalSprite(normalPath.isBlank()
                                ? new byte[0]
                                : Files.readAllBytes(Path.of(normalPath)));

                        entry.setShinySprite(shinyPath.isBlank()
                                ? new byte[0]
                                : Files.readAllBytes(Path.of(shinyPath)));

                        entry.setSeen(false);
                        entry.setCaught(false);

                        adminDao.addEntry(entry, abilities, moves);

                        System.out.println("Pokémon entry added successfully!");

                    } catch (SQLException | IOException e) {
                        System.out.println("Error: " + e.getMessage());
                    }

                    break;
                case 2:
                    adminDao = new PokedexDAO();

                    try {
                        System.out.print("Enter Pokédex number to edit: ");
                        int number = input.nextInt();

                        PokedexEntry entry = adminDao.findByNumber(number);

                        if (entry == null) {
                            System.out.println("Pokémon not found.");
                            break;
                        }

                        System.out.println("Current Name: " + entry.getName());
                        System.out.println("Current Description: " + entry.getDescription());
                        System.out.println("Current Height: " + entry.getHeight());
                        System.out.println("Current Weight: " + entry.getWeight());

                        input.nextLine();

                        System.out.print("Enter new name: ");
                        entry.setName(input.nextLine());

                        System.out.print("Enter new description: ");
                        entry.setDescription(input.nextLine());

                        System.out.print("Enter new height: ");
                        entry.setHeight(input.nextLine());

                        System.out.print("Enter new weight: ");
                        entry.setWeight(input.nextInt());

                        adminDao.updateEntry(entry);

                        System.out.println("Pokémon entry updated successfully!");

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;
                case 3:
                    adminDao = new PokedexDAO();

                    try {
                        System.out.print("Enter Pokédex number to delete: ");
                        int number = input.nextInt();

                        PokedexEntry entry = adminDao.findByNumber(number);

                        if (entry == null) {
                            System.out.println("Pokémon not found.");
                            break;
                        }

                        System.out.print("Delete " + entry.getName()
                                + "? (y/n): ");

                        String confirmation = input.next();

                        if (confirmation.equalsIgnoreCase("y")) {
                            adminDao.deleteEntry(number);

                            System.out.println("Pokémon entry deleted successfully!");
                        } else {
                            System.out.println("Deletion cancelled.");
                        }

                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }

                    break;
                case 4:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    public static List<String> parseList(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .distinct()
                .toList();
    }

    //prints the rest of the pokedex entry
    public static void printDetails(PokedexEntry pokemon) throws SQLException
    {
        PokedexDAO pokedex = new PokedexDAO();

        System.out.println("Types: " + String.join(", ", pokemon.getTypes()));
        System.out.println("Description: " + pokemon.getDescription());
        System.out.println("Height: " + pokemon.getHeight());
        System.out.println("Weight: " + pokemon.getWeight());
        System.out.println("Seen: " + pokemon.isSeen());
        System.out.println("Caught: " + pokemon.isCaught());

        String abilities = "";
        for (Ability ability : pokedex.getPossibleAbilities(pokemon.getNumber()))
        {
            if (!abilities.isEmpty())
            {
                abilities += ", ";
            }
            abilities += ability.getName();
        }
        System.out.println("Possible Abilities: " + abilities);

        String moves = "";
        for (Move move : pokedex.getPossibleMoves(pokemon.getNumber()))
        {
            if (!moves.isEmpty())
            {
                moves += ", ";
            }
            moves += move.getName();
        }
        System.out.println("Learnable Moves: " + moves);
    }

    public static void displaySprites(PokedexEntry pokemon) {
    if (GraphicsEnvironment.isHeadless()) {
        System.out.println(
                "Displaying sprites requires a graphical desktop.");
        return;
    }

    SwingUtilities.invokeLater(() -> {
        JFrame window = new JFrame(pokemon.getName() + " — Sprites");

        // Closing this window will not close the application.
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setLayout(new GridLayout(1, 2));

        window.add(createSpriteLabel(
                "Normal", pokemon.getNormalSprite()));

        window.add(createSpriteLabel(
                "Shiny", pokemon.getShinySprite()));

        window.setSize(400, 250);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    });
}

private static JLabel createSpriteLabel(String title, byte[] spriteBytes) {
    JLabel label = new JLabel(title, SwingConstants.CENTER);

    // Position the label underneath the image.
    label.setHorizontalTextPosition(SwingConstants.CENTER);
    label.setVerticalTextPosition(SwingConstants.BOTTOM);

    if (spriteBytes == null || spriteBytes.length == 0) {
        label.setText(title + ": sprite unavailable");
        return label;
    }

    try {
        var image = ImageIO.read(new ByteArrayInputStream(spriteBytes));

        if (image == null) {
            label.setText(title + ": invalid image");
        } else {
            label.setIcon(new ImageIcon(image));
        }
    } catch (java.io.IOException e) {
        label.setText(title + ": could not load image");
    }

    return label;
}


}

