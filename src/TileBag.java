import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * A bag of tiles that supports drawing and putting tiles back.
 * Uses the standard English letter distribution (without blanks for M1).
 */
public class TileBag {
    private final Deque<Tile> bag = new ArrayDeque<>();

    /**
     * Creates and shuffles a standard English Scrabble tile bag (no blanks for M1).
     */
    public TileBag() {
        // Standard counts (no blanks for M1)
        addMany('A', 9); addMany('B', 2); addMany('C', 2); addMany('D', 4);
        addMany('E',12); addMany('F', 2); addMany('G', 3); addMany('H', 2);
        addMany('I', 9); addMany('J', 1); addMany('K', 1); addMany('L', 4);
        addMany('M', 2); addMany('N', 6); addMany('O', 8); addMany('P', 2);
        addMany('Q', 1); addMany('R', 6); addMany('S', 4); addMany('T', 6);
        addMany('U', 4); addMany('V', 2); addMany('W', 2); addMany('X', 1);
        addMany('Y', 2); addMany('Z', 1);

        shuffle(); // initial randomization
    }

    private void addMany(char c, int count) {
        for (int i = 0; i < count; i++) bag.addLast(new Tile(c));
    }

    /**
     * Draw up to n tiles from the bag (fewer if bag has less).
     * @param n number of tiles requested
     * @return list of drawn tiles (0..n)
     */
    public List<Tile> draw(int n) {
        List<Tile> res = new ArrayList<>(n);
        while (n-- > 0 && !bag.isEmpty()) {
            res.add(bag.removeFirst());
        }
        return res;
    }

    /**
     * Put tiles back into the bag (front).
     * Note: we will usually call {@link #shuffle()} before the next draw
     * to avoid returning the same tiles immediately.
     * @param tiles tiles to return
     */
    public void putBack(List<Tile> tiles) {
        for (Tile t : tiles) {
            bag.addFirst(t);
        }
    }

    /**
     * Randomize the current order of tiles in the bag.
     * Call this after {@link #putBack(List)} during EXCHANGE so players
     * don't immediately redraw the same tiles.
     */
    public void shuffle() {
        List<Tile> tmp = new ArrayList<>(bag);
        bag.clear();
        Collections.shuffle(tmp);
        for (Tile t : tmp) bag.addLast(t);
    }

    /**
     * @return number of tiles remaining in the bag
     */
    public int remaining() { return bag.size(); }
}
