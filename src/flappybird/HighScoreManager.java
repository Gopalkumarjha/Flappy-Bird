package flappybird;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * HighScoreManager – persists the top 5 scores to a local file
 * (flappy_highscore.dat in the user's home directory).
 */
public class HighScoreManager {

    private static final String FILE_NAME = System.getProperty("user.home")
            + File.separator + "flappy_highscore.dat";

    private List<Integer> topScores = new ArrayList<>();

    public HighScoreManager() {
        load();
    }

    // ── Persistence ──────────────────────────────────────────────────────────

    private void load() {
        try {
            Path path = Paths.get(FILE_NAME);
            if (Files.exists(path)) {
                String content = Files.readString(path).trim();
                if (!content.isEmpty()) {
                    topScores = Arrays.stream(content.split(","))
                            .map(String::trim)
                            .map(Integer::parseInt)
                            .sorted(Collections.reverseOrder())
                            .collect(Collectors.toList());
                }
            }
        } catch (Exception e) {
            topScores = new ArrayList<>();
        }
    }

    private void save() {
        try {
            String content = topScores.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
            Files.writeString(Paths.get(FILE_NAME), content);
        } catch (IOException e) {
            // silently ignore – not critical
        }
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Submit a new score; updates and saves if it is high enough to make the leaderboard.
     *
     * @return true if the new score is a new #1 personal best
     */
    public boolean submit(int score) {
        if (score > 0 && !topScores.contains(score)) {
            topScores.add(score);
            topScores.sort(Collections.reverseOrder());
            if (topScores.size() > 5) {
                topScores = topScores.subList(0, 5); // Keep top 5
            }
            save();
            return topScores.indexOf(score) == 0; // True if it's the new #1
        }
        return false;
    }

    public List<Integer> getTopScores() { return topScores; }
    public int getHighScore() { return topScores.isEmpty() ? 0 : topScores.get(0); }
}
