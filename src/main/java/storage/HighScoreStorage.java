package storage;

import java.io.*;
import java.util.*;

public class HighScoreStorage {

    private static final String FILE_NAME = "high_scores.txt";

    public HighScoreStorage() {
        createFileIfMissing();
        addDefaultScoresIfEmpty();
    }

    private void createFileIfMissing() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Could not create high score file.");
        }
    }

    private void addDefaultScoresIfEmpty() {
        File file = new File(FILE_NAME);

        if (file.length() == 0) {
            addScore("Blackjack", "Default", 1000);
            addScore("Snake", "Default", 1000);
        }
    }

    public void addScore(String gameName, String username, int score) {
        try {
            FileWriter writer = new FileWriter(FILE_NAME, true);
            writer.write(gameName + "," + username + "," + score + "\n");
            writer.close();
        } catch (IOException e) {
            System.out.println("Could not save high score.");
        }
    }

    public ArrayList<String> getTopScores(String gameName) {
        ArrayList<ScoreEntry> scores = new ArrayList<>();

        try {
            File file = new File(FILE_NAME);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");

                if (parts.length == 3 && parts[0].equals(gameName)) {
                    String username = parts[1];
                    int score = Integer.parseInt(parts[2]);
                    scores.add(new ScoreEntry(username, score));
                }
            }

            scanner.close();
        } catch (Exception e) {
            System.out.println("Could not read high scores.");
        }

        scores.sort((a, b) -> b.getScore() - a.getScore());

        ArrayList<String> topScores = new ArrayList<>();

        for (int i = 0; i < scores.size() && i < 5; i++) {
            ScoreEntry entry = scores.get(i);
            topScores.add(entry.getUsername() + ": " + entry.getScore());
        }

        return topScores;
    }

    private static class ScoreEntry {
        private String username;
        private int score;

        public ScoreEntry(String username, int score) {
            this.username = username;
            this.score = score;
        }

        public String getUsername() {
            return username;
        }

        public int getScore() {
            return score;
        }
    }
}
