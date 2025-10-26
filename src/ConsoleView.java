import java.util.List;

/**
 * Minimal console view that prints board, racks, scores, and messages.
 */
public class ConsoleView {

    /**
     * Prints the current board as a 15x15 ASCII grid with coordinates.
     * @param board board to render
     */
    public void showBoard(Board board) {
        System.out.print("    ");
        for (int c = 0; c < Board.SIZE; c++) {
            char col = (char) ('A' + c);
            System.out.print(col + " ");
        }
        System.out.println();
        for (int r = 0; r < Board.SIZE; r++) {
            String rowLabel = String.valueOf(r + 1);
            if (rowLabel.length() == 1) rowLabel = " " + rowLabel + " ";
            else if (rowLabel.length() == 2) rowLabel = " " + rowLabel;
            System.out.print(rowLabel + " ");
            for (int c = 0; c < Board.SIZE; c++) {
                Tile t = board.get(r, c);
                System.out.print((t == null ? '.' : t.getLetter()) + " ");
            }
            System.out.println();
        }
    }

    /**
     * Prints the current player's rack.
     * @param p current player
     */
    public void showRack(Player p) {
        System.out.print(p.getName() + "'s rack: ");
        for (Tile t : p.rack()) {
            System.out.print(t.getLetter() + " ");
        }
        System.out.println();
    }

    /**
     * Prints all player scores.
     * @param players list of players
     */
    public void showScores(List<Player> players) {
        System.out.println("Scores:");
        for (Player p : players) {
            System.out.println(" - " + p.getName() + ": " + p.getScore());
        }
    }

    /**
     * Prints a message for the last action result.
     * @param result turn result
     */
    public void showTurnResult(TurnResult result) {
        System.out.println(result.getMessage());
    }

    /**
     * Prints tiny help for commands.
     */
    public void showHelp() {
        System.out.println("Commands:");
        System.out.println(" PLACE <coord> <ACROSS|DOWN> <WORD>   e.g., PLACE H8 ACROSS HELLO");
        System.out.println(" EXCHANGE <LETTERS>                   e.g., EXCHANGE AEI");
        System.out.println(" PASS");
        System.out.println(" BOARD | RACK | SCORES | HELP | QUIT");
    }
}
