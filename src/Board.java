import java.util.ArrayList;
import java.util.List;

/**
 * 15x15 Scrabble board storing placed tiles.
 * M1: no premium squares or blanks; tiles placed are permanent.
 */
public class Board {
    public static final int SIZE = 15;
    private final Tile[][] grid = new Tile[SIZE][SIZE];

    /**
     * Gets the tile at (row,col).
     * @param row zero-based row
     * @param col zero-based col
     * @return tile or null if empty
     */
    public Tile get(int row, int col) { return grid[row][col]; }

    /**
     * Checks if a cell is empty and in bounds.
     * @param row row
     * @param col col
     * @return true if empty
     */
    public boolean empty(int row, int col) {
        return inBounds(row, col) && grid[row][col] == null;
    }

    /**
     * Checks if coordinates are on the 15x15 board.
     * @param r row
     * @param c col
     * @return true if in bounds
     */
    public boolean inBounds(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    /**
     * @return true if the board currently has at least one tile
     */
    public boolean hasAnyTiles() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] != null) return true;
            }
        }
        return false;
    }

    /**
     * Converts a coordinate like "H8" to zero-based row/col.
     * @param coord e.g., "H8" (A–O, 1–15)
     * @return int[2] = {row, col}
     * @throws IllegalArgumentException if invalid
     */
    public static int[] parseCoord(String coord) {
        if (coord == null || coord.length() < 2 || coord.length() > 3) {
            throw new IllegalArgumentException("Bad coord: " + coord);
        }
        char colChar = Character.toUpperCase(coord.charAt(0));
        int col = colChar - 'A';
        int row = Integer.parseInt(coord.substring(1)) - 1;
        if (col < 0 || col >= SIZE || row < 0 || row >= SIZE) {
            throw new IllegalArgumentException("Coord out of range: " + coord);
        }
        return new int[]{row, col};
    }

    /**
     * Checks basic M1 legality WITHOUT dictionary:
     * - Fits on board.
     * - Does not overwrite different letters.
     * - If first move, covers center (H8).
     * - If not first move, touches at least one existing tile.
     *
     * @param startR start row
     * @param startC start col
     * @param dir direction
     * @param word uppercase word
     * @param isFirstMove true if this is the game's first move
     * @return error message if illegal, else null if OK
     */
    public String basicLegality(int startR, int startC, Direction dir, String word, boolean isFirstMove) {
        int dr = dir == Direction.ACROSS ? 0 : 1;
        int dc = dir == Direction.ACROSS ? 1 : 0;

        // Fits and no conflicting overwrite.
        for (int i = 0; i < word.length(); i++) {
            int r = startR + i * dr;
            int c = startC + i * dc;
            if (!inBounds(r, c)) return "Word does not fit on board.";
            Tile existing = grid[r][c];
            if (existing != null && existing.getLetter() != word.charAt(i)) {
                return "Cannot overwrite a different letter.";
            }
        }

        // Must cover center on first move.
        int center = 7; // 0-based; H8
        if (isFirstMove) {
            boolean coversCenter = false;
            for (int i = 0; i < word.length(); i++) {
                int r = startR + i * dr, c = startC + i * dc;
                if (r == center && c == center) { coversCenter = true; break; }
            }
            if (!coversCenter) return "First move must cover center (H8).";
        } else {
            // Must touch at least one existing tile (adjacency or overlap).
            boolean touches = false;
            for (int i = 0; i < word.length() && !touches; i++) {
                int r = startR + i * dr, c = startC + i * dc;
                if (grid[r][c] != null) { touches = true; break; } // overlap allowed if same letter
                // Check 4-neighborhood for adjacency
                if ((inBounds(r-1,c) && grid[r-1][c]!=null) ||
                        (inBounds(r+1,c) && grid[r+1][c]!=null) ||
                        (inBounds(r,c-1) && grid[r][c-1]!=null) ||
                        (inBounds(r,c+1) && grid[r][c+1]!=null)) {
                    touches = true;
                }
            }
            if (!touches) return "Placement must touch existing tiles.";
        }
        return null;
    }

    /**
     * Computes the main word string that will appear after placement.
     * @param startR start row
     * @param startC start col
     * @param dir direction
     * @param word intended letters (uppercase)
     * @return resultant main word string
     */
    public String computeMainWord(int startR, int startC, Direction dir, String word) {
        int dr = dir == Direction.ACROSS ? 0 : 1;
        int dc = dir == Direction.ACROSS ? 1 : 0;

        // Determine the "front" by scanning backwards over existing tiles.
        int r0 = startR, c0 = startC;
        while (true) {
            int pr = r0 - dr, pc = c0 - dc;
            if (!inBounds(pr, pc) || grid[pr][pc] == null) break;
            r0 = pr; c0 = pc;
        }

        // Walk forward building the string, using existing tiles or new letters.
        StringBuilder sb = new StringBuilder();
        int r = r0, c = c0;
        int endR = startR + (word.length()-1)*dr;
        int endC = startC + (word.length()-1)*dc;

        while (inBounds(r, c)) {
            Character ch = null;
            Tile t = grid[r][c];
            if (t != null) {
                ch = t.getLetter();
            } else {
                boolean withinSpan =
                        (dr == 0 && r == startR && c >= startC && c <= endC) ||
                                (dc == 0 && c == startC && r >= startR && r <= endR);
                if (withinSpan) {
                    int offset = (dr == 0) ? (c - startC) : (r - startR);
                    ch = word.charAt(offset);
                }
            }
            if (ch == null) break;
            sb.append(ch);
            r += dr; c += dc;
        }
        return sb.toString();
    }

    /**
     * Computes all cross-words created by the placement (excluding the main word).
     * @param startR start row
     * @param startC start col
     * @param dir direction
     * @param word intended letters (uppercase)
     * @return list of cross-word strings (length >= 2)
     */
    public List<String> computeCrossWords(int startR, int startC, Direction dir, String word) {
        List<String> result = new ArrayList<>();
        int dr = dir == Direction.ACROSS ? 0 : 1;
        int dc = dir == Direction.ACROSS ? 1 : 0;
        int pdr = (dr == 0) ? 1 : 0;     // perpendicular row delta
        int pdc = (dc == 0) ? 1 : 0;     // perpendicular col delta

        for (int i = 0; i < word.length(); i++) {
            int r = startR + i * dr, c = startC + i * dc;

            // Only consider a cross if we are placing a new letter at this cell.
            if (grid[r][c] != null) continue;

            // Scan backwards along the perpendicular until empty/out.
            int r0 = r, c0 = c;
            while (inBounds(r0 - pdr, c0 - pdc) && grid[r0 - pdr][c0 - pdc] != null) {
                r0 -= pdr; c0 -= pdc;
            }

            // Build the perpendicular word including the newly placed letter.
            StringBuilder sb = new StringBuilder();
            int rr = r0, cc = c0;
            while (inBounds(rr, cc)) {
                char ch;
                if (rr == r && cc == c) {
                    ch = word.charAt(i);
                } else {
                    Tile t = grid[rr][cc];
                    if (t == null) break;
                    ch = t.getLetter();
                }
                sb.append(ch);
                rr += pdr; cc += pdc;
            }

            if (sb.length() >= 2) result.add(sb.toString());
        }
        return result;
    }

    /**
     * Writes new letters of the word to empty cells (no validation here).
     * @param startR start row
     * @param startC start col
     * @param dir direction
     * @param word uppercase word to place
     */
    public void write(int startR, int startC, Direction dir, String word) {
        int dr = dir == Direction.ACROSS ? 0 : 1;
        int dc = dir == Direction.ACROSS ? 1 : 0;
        for (int i = 0; i < word.length(); i++) {
            int r = startR + i * dr, c = startC + i * dc;
            if (grid[r][c] == null) {
                grid[r][c] = new Tile(word.charAt(i));
            }
        }
    }
}
