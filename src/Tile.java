import java.util.HashMap;
import java.util.Map;

/**
 * Represents a Scrabble tile (letter + point value).
 * This class also exposes a static point map for quick scoring.
 */
public final class Tile {
    private final char letter;
    private final int points;

    private static final Map<Character, Integer> POINTS = new HashMap<>();
    static {
        // Standard English Scrabble letter points (no blanks in M1).
        put('A', 1); put('B', 3); put('C', 3); put('D', 2); put('E', 1);
        put('F', 4); put('G', 2); put('H', 4); put('I', 1); put('J', 8);
        put('K', 5); put('L', 1); put('M', 3); put('N', 1); put('O', 1);
        put('P', 3); put('Q',10); put('R', 1); put('S', 1); put('T', 1);
        put('U', 1); put('V', 4); put('W', 4); put('X', 8); put('Y', 4);
        put('Z',10);
    }
    private static void put(char c, int p) { POINTS.put(c, p); }

    /**
     * Create a tile for the given uppercase letter.
     * @param letter uppercase A–Z
     */
    public Tile(char letter) {
        this.letter = Character.toUpperCase(letter);
        this.points = POINTS.getOrDefault(this.letter, 0);
    }

    /**
     * @return the uppercase letter on this tile
     */
    public char getLetter() { return letter; }

    /**
     * @return the base points for this tile (no premiums in M1)
     */
    public int getPoints() { return points; }

    /**
     * Static convenience scoring for a letter.
     * @param c uppercase letter
     * @return points for that letter
     */
    public static int pointsFor(char c) {
        return POINTS.getOrDefault(Character.toUpperCase(c), 0);
    }
}
