import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Represents a player with a rack of up to 7 tiles and a score.
 */
public class Player {
    private final String name;
    private final List<Tile> rack = new ArrayList<>(7);
    private int score = 0;

    /**
     * Create a player with a name.
     * @param name player name
     */
    public Player(String name) { this.name = name; }

    /**
     * @return player name
     */
    public String getName() { return name; }

    /**
     * @return copy of rack contents (defensive copy)
     */
    public List<Tile> rack() { return new ArrayList<>(rack); }

    /**
     * @return current score
     */
    public int getScore() { return score; }

    /**
     * Adds points to this player's score.
     * @param delta points to add
     */
    public void addScore(int delta) { this.score += delta; }

    /**
     * Draws tiles until the rack has 7 tiles or the bag is empty.
     * @param bag tile bag
     */
    public void drawUp(TileBag bag) {
        int need = Math.max(0, 7 - rack.size());
        rack.addAll(bag.draw(need));
    }

    /**
     * Checks if the rack has the letters required to place the word at the given path,
     * considering board letters already present (only new letters must be provided).
     * @param board board
     * @param startR start row
     * @param startC start col
     * @param dir direction
     * @param word uppercase word
     * @return true if rack supplies all needed letters
     */
    public boolean hasLettersFor(Board board, int startR, int startC, Direction dir, String word) {
        List<Character> needed = neededLetters(board, startR, startC, dir, word);
        List<Character> have = new ArrayList<>();
        for (Tile t : rack) have.add(t.getLetter());

        for (char ch : needed) {
            int idx = have.indexOf(ch);
            if (idx < 0) return false;
            have.remove(idx);
        }
        return true;
    }

    /**
     * Removes from the rack the letters actually placed on the board (not shared with existing tiles).
     * @param board board
     * @param startR start row
     * @param startC start col
     * @param dir direction
     * @param word uppercase word
     */
    public void consumeLetters(Board board, int startR, int startC, Direction dir, String word) {
        List<Character> needed = neededLetters(board, startR, startC, dir, word);
        for (char ch : needed) {
            Iterator<Tile> it = rack.iterator();
            while (it.hasNext()) {
                if (it.next().getLetter() == ch) {
                    it.remove();
                    break;
                }
            }
        }
    }

    /**
     * Remove specific letters directly from the rack (used by EXCHANGE).
     * @param letters letters to remove (uppercase)
     * @return list of removed tiles in the order removed; null if any letter is missing
     */
    public List<Tile> removeLetters(String letters) {
        List<Tile> removed = new ArrayList<>();
        for (int i = 0; i < letters.length(); i++) {
            char target = letters.charAt(i);
            boolean ok = false;
            Iterator<Tile> it = rack.iterator();
            while (it.hasNext()) {
                Tile t = it.next();
                if (t.getLetter() == target) {
                    it.remove();
                    removed.add(t);
                    ok = true;
                    break;
                }
            }
            if (!ok) {
                // rollback: put removed back
                rack.addAll(removed);
                return null;
            }
        }
        return removed;
    }

    /**
     * Add tiles directly to the rack (used after EXCHANGE draw).
     * @param tiles tiles to add
     */
    public void addTiles(List<Tile> tiles) {
        rack.addAll(tiles);
    }

    private List<Character> neededLetters(Board board, int startR, int startC, Direction dir, String word) {
        List<Character> res = new ArrayList<>();
        int dr = dir == Direction.ACROSS ? 0 : 1;
        int dc = dir == Direction.ACROSS ? 1 : 0;
        for (int i = 0; i < word.length(); i++) {
            int r = startR + i * dr, c = startC + i * dc;
            if (board.get(r, c) == null) {
                res.add(word.charAt(i));
            }
        }
        return res;
    }
}
