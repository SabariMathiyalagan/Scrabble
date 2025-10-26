import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws Exception {
        List<String> words;

        // ✅ Hardcode the path to your dictionary file

        String path = "src/dictionary.txt";
        try {
            words = Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8)
                    .stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            // Fallback if file missing
            System.out.println("⚠️ Could not read dictionary file, using fallback words.");
            words = Arrays.asList(
                    "HELLO","WORLD","WORD","WORDS","AT","TO","HE","SHE",
                    "HERO","ROW","LOW","HOW","OWL","CAT","DOG","JAVA","CODE","PLAY","GAME"
            );
        }
        System.out.println("Words" + words);

        Dictionary dict = new Dictionary(words);
        Game game = new Game(dict);
        ConsoleView view = new ConsoleView();
        GameController controller = new GameController(game, view);
        controller.run();
    }
}
