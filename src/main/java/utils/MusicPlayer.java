package utils;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Simple background music helper (Project 3 extra credit).
 *
 * This plays local mp3 files from the resources folder and loops them.
 * If a file is missing or Media can't load, it fails safely (no crash).
 */
public class MusicPlayer {
    private static MediaPlayer currentPlayer;
    private static String currentResource;

    private MusicPlayer() {
        // utility class
    }

    public static void playLoop(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            return;
        }

        // Avoid restarting the same track over and over.
        if (resourcePath.equals(currentResource) && currentPlayer != null) {
            return;
        }

        stop();

        try {
            var url = MusicPlayer.class.getClassLoader().getResource(resourcePath);
            if (url == null) {
                // Resource missing: do nothing (do not crash)
                return;
            }

            Media media = new Media(url.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setVolume(0.18); // soft looping music
            player.play();

            currentPlayer = player;
            currentResource = resourcePath;
        } catch (Exception ignored) {
            // Media can fail to load for many reasons; ignore to keep app stable.
            currentPlayer = null;
            currentResource = null;
        }
    }

    public static void stop() {
        try {
            if (currentPlayer != null) {
                currentPlayer.stop();
                currentPlayer.dispose();
            }
        } catch (Exception ignored) {
            // ignore
        } finally {
            currentPlayer = null;
            currentResource = null;
        }
    }
}

