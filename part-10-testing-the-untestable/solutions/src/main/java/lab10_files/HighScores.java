package lab10_files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

/**
 * Keeps high scores in a text file, one "player;score" per line.
 * Where the file lives is the caller's decision, e.g. Path.of(System.getProperty("user.home"), ".mygame", "highscores.txt").
 */
public class HighScores {
    private final Path file;

    public HighScores(Path file) {
        this.file = file;
    }

    public void add(String player, int score) throws IOException {
        Files.writeString(file, player + ";" + score + System.lineSeparator(), CREATE, APPEND);
    }

    /** The best n scores, highest first, formatted as "player score". */
    public List<String> top(int n) throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }
        return Files.readAllLines(file).stream()
                .map(line -> line.split(";"))
                .sorted(Comparator.comparingInt((String[] parts) -> Integer.parseInt(parts[1])).reversed())
                .limit(n)
                .map(parts -> parts[0] + " " + parts[1])
                .toList();
    }
}
