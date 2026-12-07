import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        int choice = 0;
        Scanner  input = new Scanner(System.in);

        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connected to PokeTracker successfully!");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }

        while (choice != 8) {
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
        System.out.println("8. Exit");
    }

    public static void displayPartyMenu() {
        System.out.println("===== POKÉMON PARTY MANAGEMENT =====");
        System.out.println("1. View Pokémon Party");
        System.out.println("2. Add Pokémon to Party");
        System.out.println("3. Change Pokémon Ability");
        System.out.println("4. Manage Pokémon Moves");
        System.out.println("5. Return to Main Menu");
    }

    public static void manageParty(Scanner input) {
        int partyChoice = 0;

        while (partyChoice != 5) {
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
                    System.out.println("Adding Pokémon to party...");
                    break;

                case 3:
                    System.out.println("Changing Pokémon ability...");
                    break;

                case 4:
                    System.out.println("Managing Pokémon moves...");
                    break;

                case 5:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}