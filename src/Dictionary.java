import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Simple in-memory dictionary using a HashSet of uppercase words.
 */
public class Dictionary {
    private final Set<String> words;

    /**
     * Create a dictionary from a collection of words (case-insensitive).
     * @param wordList list of words
     */
    public Dictionary(Collection<String> wordList) {
        this.words = new HashSet<>();
        for (String w : wordList) {
            if (w != null && !w.isEmpty()) {
                words.add(w.trim().toUpperCase());
            }
        }
    }

    /**
     * Checks if a word exists in the dictionary.
     * @param word input word (any case)
     * @return true if valid
     */
    public boolean isValid(String word) {
        if (word == null || word.isEmpty()) return false;
        return words.contains(word.toUpperCase());
    }
}
