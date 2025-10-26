import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Minimal controller that reads commands from stdin and orchestrates turns.
 */
public class GameController {
    private final Game game;
    private final ConsoleView view;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Create a controller with a game model and a console view.
     * @param game model
     * @param view console view
     */
    public GameController(Game game, ConsoleView view) {
        this.game = game;
        this.view = view;
    }

    /**
     * Starts an interactive session: prompts for players, then loops for commands.
     */
    public void run() {
        System.out.println("Welcome to Scrabble (M1).");
        List<String> names = promptPlayers();
        game.start(names);
        view.showHelp();
        loop();
    }

    private List<String> promptPlayers() {
        List<String> names = new ArrayList<>();
        System.out.print("Enter number of players (2-4): ");
        int n = readIntInRange(2, 4);
        for (int i = 1; i <= n; i++) {
            System.out.print("Name for player " + i + ": ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Player" + i;
            names.add(name);
        }
        return names;
    }

    private int readIntInRange(int lo, int hi) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v >= lo && v <= hi) return v;
            } catch (NumberFormatException ignored) {}
            System.out.print("Please enter a number between " + lo + " and " + hi + ": ");
        }
    }

    private void loop() {
        while (true) {
            Player cur = game.currentPlayer();
            System.out.println();
            System.out.println("== " + cur.getName() + "'s turn ==");
            view.showBoard(game.getBoard());
            view.showScores(game.getPlayers());
            view.showRack(cur);
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            String up = line.toUpperCase(Locale.ROOT);
            if (up.equals("QUIT")) {
                System.out.println("Goodbye!");
                break;
            } else if (up.equals("HELP")) {
                view.showHelp();
                continue;
            } else if (up.equals("BOARD")) {
                view.showBoard(game.getBoard());
                continue;
            } else if (up.equals("RACK")) {
                view.showRack(cur);
                continue;
            } else if (up.equals("SCORES")) {
                view.showScores(game.getPlayers());
                continue;
            } else if (up.startsWith("PLACE ")) {
                handlePlace(line);
            } else if (up.startsWith("EXCHANGE ")) {
                handleExchange(line);
            } else if (up.equals("PASS")) {
                TurnResult tr = game.pass();
                view.showTurnResult(tr);
            } else {
                System.out.println("Unknown command. Type HELP.");
            }
        }
    }

    private void handlePlace(String raw) {
        // Expected: PLACE <coord> <ACROSS|DOWN> <WORD>
        String[] parts = raw.trim().split("\\s+");
        if (parts.length != 4) {
            System.out.println("Usage: PLACE <coord> <ACROSS|DOWN> <WORD>");
            return;
        }
        String coord = parts[1];
        Direction dir;
        try {
            dir = Direction.valueOf(parts[2].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            System.out.println("Direction must be ACROSS or DOWN.");
            return;
        }
        String word = parts[3];
        TurnResult tr = game.place(coord, dir, word);
        view.showTurnResult(tr);
    }

    private void handleExchange(String raw) {
        // Expected: EXCHANGE <LETTERS>
        String[] parts = raw.trim().split("\\s+");
        if (parts.length != 2) {
            System.out.println("Usage: EXCHANGE <LETTERS>");
            return;
        }
        TurnResult tr = game.exchange(parts[1]);
        view.showTurnResult(tr);
    }
}
