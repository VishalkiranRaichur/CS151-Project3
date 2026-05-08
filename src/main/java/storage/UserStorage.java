package storage;

import java.io.*;
import java.util.Scanner;
import utils.EncryptionUtil;

public class UserStorage {

    private static final String FILE_NAME = "user_accounts.txt";
    private static final String ENC_PREFIX = "ENC:";

    public UserStorage() {
        createFileIfMissing();
    }

    private void createFileIfMissing() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Could not create user file.");
        }
    }

    public boolean createAccount(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            return false;
        }

        if (accountExists(username)) {
            return false;
        }

        try {
            FileWriter writer = new FileWriter(FILE_NAME, true);
            // Store password in a simple reversible encrypted form (extra credit requirement).
            writer.write(username + "," + ENC_PREFIX + EncryptionUtil.encrypt(password) + "\n");
            writer.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean login(String username, String password) {
        try {
            File file = new File(FILE_NAME);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");

                if (parts.length == 2) {
                    if (!parts[0].equals(username)) {
                        continue;
                    }

                    String stored = parts[1];

                    // New accounts: encrypted storage
                    if (stored.startsWith(ENC_PREFIX)) {
                        String storedEncrypted = stored.substring(ENC_PREFIX.length());
                        String inputEncrypted = EncryptionUtil.encrypt(password);
                        if (storedEncrypted.equals(inputEncrypted)) {
                            scanner.close();
                            return true;
                        }
                    } else {
                        // Backward compatibility: old accounts may still be plaintext.
                        if (stored.equals(password)) {
                            scanner.close();
                            return true;
                        }
                    }
                }
            }

            scanner.close();
        } catch (FileNotFoundException e) {
            return false;
        }

        return false;
    }

    private boolean accountExists(String username) {
        try {
            File file = new File(FILE_NAME);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");

                if (parts.length >= 1 && parts[0].equals(username)) {
                    scanner.close();
                    return true;
                }
            }

            scanner.close();
        } catch (FileNotFoundException e) {
            return false;
        }

        return false;
    }

}
