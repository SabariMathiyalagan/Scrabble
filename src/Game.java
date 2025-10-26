import java.util.ArrayList;
import java.util.List;

/**
 * Top-level game coordinator: players, board, bag, dictionary, and turns.
 * Implements minimal M1 rules and scoring (no premiums/blanks).
 */
public class Game {
    private final Board board = new Board();
    private final List<Player> players = new ArrayList<>();
    private final TileBag bag = new TileBag();
    private final Dictionary dictionary;
    private int currentIdx = 0;
    private boolean firstMoveDone = false;

    /**
     * Create a game with a given dictionary.
     * @param dictionary dictionary of legal words
     */
    public Game(Dictionary dictionary) {
        this.dictionary = dictionary;
    }

    /**
     * Starts a new game with 2..4 players and draws initial racks.
     * @param playerNames list of player names (size 2..4)
     */
    public void start(List<String> playerNames) {
        if (playerNames == null || playerNames.size() < 2 || playerNames.size() > 4) {
            throw new IllegalArgumentException("Need 2 to 4 players.");
        }
        players.clear();
        for (String name : playerNames) {
            Player p = new Player(name);
            p.drawUp(bag);
            players.add(p);
        }
        currentIdx = 0;
        firstMoveDone = board.hasAnyTiles(); // false on fresh start
    }

    /**
     * @return the current player
     */
    public Player currentPlayer() { return players.get(currentIdx); }

    /**
     * @return the underlying board
     */
    public Board getBoard() { return board; }

    /**
     * @return copy of players list
     */
    public List<Player> getPlayers() { return new ArrayList<>(players); }

    public TurnResult place(String coord, Direction dir, String rawWord) {
        if (rawWord == null || rawWord.isEmpty()) {
            return new TurnResult(false, "Word cannot be empty.", 0);
        }
        String word = rawWord.toUpperCase();

        int[] rc;
        try {
            rc = Board.parseCoord(coord);
        } catch (IllegalArgumentException ex) {
            return new TurnResult(false, ex.getMessage(), 0);
        }
        int r = rc[0], c = rc[1];

        // Basic placement legality (fit, overwrite, center/touch)
        String err = board.basicLegality(r, c, dir, word, !firstMoveDone);
        if (err != null) return new TurnResult(false, err, 0);

        Player p = currentPlayer();

        // Rack sufficiency for new letters (uses current board before writing)
        if (!p.hasLettersFor(board, r, c, dir, word)) {
            return new TurnResult(false, "You don't have the needed letters.", 0);
        }

        // Dictionary validation: main word + crosses (computed pre-write)
        String main = board.computeMainWord(r, c, dir, word);
        if (!dictionary.isValid(main)) {
            return new TurnResult(false, "Main word not in dictionary: " + main, 0);
        }
        List<String> crosses = board.computeCrossWords(r, c, dir, word);
        for (String w : crosses) {
            if (!dictionary.isValid(w)) {
                return new TurnResult(false, "Invalid cross word: " + w, 0);
            }
        }

        // ✅ FIX: remove rack letters BEFORE writing to the board
        p.consumeLetters(board, r, c, dir, word);
        board.write(r, c, dir, word);
        p.drawUp(bag);
        firstMoveDone = true;

        // Score (no premiums)
        int score = scoreWord(main);
        for (String w : crosses) score += scoreWord(w);
        p.addScore(score);

        nextPlayer();
        return new TurnResult(true, "Placed " + main + " for " + score + " points.", score);
    }


    private int scoreWord(String w) {
        int s = 0;
        for (int i = 0; i < w.length(); i++) s += Tile.pointsFor(w.charAt(i));
        return s;
    }

    private void nextPlayer() {
        currentIdx = (currentIdx + 1) % players.size();
    }

    /**
     * Exchanges specified letters from the current rack with new tiles from the bag
     * and passes the turn. Requires the bag to have at least that many tiles.
     *
     * @param letters letters to exchange (any case)
     * @return TurnResult indicating outcome
     */
    public TurnResult exchange(String letters) {
        if (letters == null || letters.isEmpty()) {
            return new TurnResult(false, "Nothing to exchange.", 0);
        }
        String upper = letters.toUpperCase();
        Player p = currentPlayer();

        if (bag.remaining() < upper.length()) {
            return new TurnResult(false, "Not enough tiles in the bag to exchange.", 0);
        }

        List<Tile> removed = p.removeLetters(upper);
        if (removed == null) {
            return new TurnResult(false, "You don't have those letters.", 0);
        }

        // Return the old tiles, shuffle the bag, then draw the replacements.
        bag.putBack(removed);
        bag.shuffle(); // <-- ensures you won't instantly redraw the same tiles
        List<Tile> drawn = bag.draw(removed.size());
        p.addTiles(drawn);

        nextPlayer();
        return new TurnResult(true, "Exchanged " + removed.size() + " tiles.", 0);
    }
    /**
     * Pass the turn without playing.
     * @return TurnResult indicating a pass
     */
    public TurnResult pass() {
        nextPlayer();
        return new TurnResult(true, "Passed turn.", 0);
    }
}
