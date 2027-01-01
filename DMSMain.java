import java.io.Console;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Scanner;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.JFileChooser;

/**
 * A small local Document Management System.
 *
 * Features:
 * - Local account registration and login with PBKDF2 password hashing.
 * - Persistent document metadata and file storage.
 * - Upload, list, download and delete documents.
 *
 * This is an educational, single-machine application. It is not a
 * multi-user network service and does not replace OS-level file permissions,
 * backups, malware scanning or a production identity-management system.
 */
public class DMSMain {
    private static final Path DATA_DIR = Paths.get("DMS_Data");
    private static final Path DOCUMENTS_DIR = DATA_DIR.resolve("documents");
    private static final Path USERS_FILE = DATA_DIR.resolve("users.properties");
    private static final Path DOCUMENTS_FILE = DATA_DIR.resolve("documents.properties");

    private static final int PBKDF2_ITERATIONS = 600_000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final long MAX_FILE_SIZE = 25L * 1024L * 1024L;

    private final Scanner scanner = new Scanner(System.in);
    private final Properties users = new Properties();
    private final Properties documents = new Properties();
    private String currentUser;

    public static void main(String[] args) {
        try {
            new DMSMain().start();
        } catch (IOException e) {
            System.out.println("Unable to start DMS: " + e.getMessage());
        }
    }

    private void start() throws IOException {
        Files.createDirectories(DOCUMENTS_DIR);
        loadProperties();

        System.out.println("====================================");
        System.out.println("     DOCUMENT MANAGEMENT SYSTEM");
        System.out.println("====================================");

        if (!authenticate()) {
            System.out.println("Goodbye.");
            return;
        }

        int choice;
        do {
            printMenu();
            choice = readInteger("Choose an option: ");

            switch (choice) {
                case 1:
                    uploadDocument();
                    break;
                case 2:
                    listDocuments();
                    break;
                case 3:
                    downloadDocument();
                    break;
                case 4:
                    deleteDocument();
                    break;
                case 5:
                    System.out.println("Logged out. Thank you for using DMS.");
                    break;
                default:
                    System.out.println("Invalid choice. Select 1 to 5.");
            }
        } while (choice != 5);
    }

    private void loadProperties() throws IOException {
        if (Files.exists(USERS_FILE)) {
            try (java.io.InputStream in = Files.newInputStream(USERS_FILE)) {
                users.load(in);
            }
        }
        if (Files.exists(DOCUMENTS_FILE)) {
            try (java.io.InputStream in = Files.newInputStream(DOCUMENTS_FILE)) {
                documents.load(in);
            }
        }
    }

    private boolean authenticate() throws IOException {
        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            int choice = readInteger("Choose: ");

            if (choice == 3) {
                return false;
            }
            if (choice != 1 && choice != 2) {
                System.out.println("Invalid choice.");
                continue;
            }

            String username = readLine("Username: ").toLowerCase(Locale.ROOT);
            if (!isValidUsername(username)) {
                System.out.println("Use 3-32 characters: letters, numbers, dot, dash or underscore.");
                continue;
            }

            char[] password = readPassword("Password: ");
            try {
                if (choice == 1) {
                    if (users.containsKey(userKey(username) + ".salt")) {
                        System.out.println("That username already exists.");
                        continue;
                    }
                    if (password.length < 8) {
                        System.out.println("Password must contain at least 8 characters.");
                        continue;
                    }

                    byte[] salt = new byte[SALT_LENGTH];
                    new SecureRandom().nextBytes(salt);
                    byte[] hash = hashPassword(password, salt);

                    users.setProperty(userKey(username) + ".salt", Base64.getEncoder().encodeToString(salt));
                    users.setProperty(userKey(username) + ".hash", Base64.getEncoder().encodeToString(hash));
                    saveUsers();
                    System.out.println("Account created. You can now log in.");
                } else if (verifyPassword(username, password)) {
                    currentUser = username;
                    System.out.println("\nWelcome, " + currentUser + "!");
                    return true;
                } else {
                    System.out.println("Invalid username or password.");
                }
            } catch (GeneralSecurityException e) {
                System.out.println("Authentication error. Please try again.");
            } finally {
                java.util.Arrays.fill(password, '\0');
            }
        }
    }

    private boolean verifyPassword(String username, char[] password)
            throws GeneralSecurityException {
        String saltText = users.getProperty(userKey(username) + ".salt");
        String hashText = users.getProperty(userKey(username) + ".hash");
        if (saltText == null || hashText == null) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(saltText);
        byte[] expected = Base64.getDecoder().decode(hashText);
        byte[] actual = hashPassword(password, salt);
        return MessageDigest.isEqual(expected, actual);
    }

    static byte[] hashPassword(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, HASH_LENGTH * 8);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    static boolean isValidUsername(String username) {
        return username != null && username.matches("[A-Za-z0-9_.-]{3,32}");
    }

    static void removeDocumentMetadata(Properties metadata, int documentId) {
        String prefix = "doc." + documentId + ".";
        List<String> keysToRemove = new ArrayList<>();
        for (String key : metadata.stringPropertyNames()) {
            if (key.startsWith(prefix)) {
                keysToRemove.add(key);
            }
        }
        for (String key : keysToRemove) {
            metadata.remove(key);
        }
    }

    private static String userKey(String username) {
        return "user." + username;
    }

    private void saveUsers() throws IOException {
        try (java.io.OutputStream out = Files.newOutputStream(USERS_FILE)) {
            users.store(out, "DMS account password hashes - never store plaintext passwords");
        }
    }

    private void saveDocuments() throws IOException {
        try (java.io.OutputStream out = Files.newOutputStream(DOCUMENTS_FILE)) {
            documents.store(out, "DMS document metadata");
        }
    }

    private void uploadDocument() {
        Path selected = chooseFile(false);
        if (selected == null) {
            System.out.println("Upload cancelled.");
            return;
        }

        try {
            Path source = selected.toRealPath();
            if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS) || !Files.isReadable(source)) {
                System.out.println("Select a readable regular file.");
                return;
            }
            long size = Files.size(source);
            if (size <= 0 || size > MAX_FILE_SIZE) {
                System.out.println("File must be between 1 byte and 25 MB.");
                return;
            }

            int id = nextDocumentId();
            String originalName = source.getFileName().toString();
            Path storedFile = DOCUMENTS_DIR.resolve(id + ".blob");

            Files.copy(source, storedFile);
            documents.setProperty("doc." + id + ".name", originalName);
            documents.setProperty("doc." + id + ".owner", currentUser);
            documents.setProperty("doc." + id + ".size", Long.toString(size));
            documents.setProperty("doc." + id + ".uploadedAt", Instant.now().toString());

            try {
                saveDocuments();
            } catch (IOException e) {
                Files.deleteIfExists(storedFile);
                throw e;
            }

            System.out.println("Document uploaded. Assigned ID: " + id);
        } catch (IOException e) {
            System.out.println("Upload failed: " + e.getMessage());
        }
    }

    private void listDocuments() {
        List<Integer> ids = getOwnedDocumentIds();
        if (ids.isEmpty()) {
            System.out.println("No documents found for this account.");
            return;
        }

        System.out.println("\nYour documents:");
        for (int id : ids) {
            String name = documents.getProperty("doc." + id + ".name", "Unnamed");
            String size = documents.getProperty("doc." + id + ".size", "Unknown");
            String date = documents.getProperty("doc." + id + ".uploadedAt", "Unknown");
            System.out.println("ID: " + id + " | " + name + " | " + size + " bytes | " + date);
        }
    }

    private void downloadDocument() {
        int id = readInteger("Document ID to download: ");
        if (!ownsDocument(id)) {
            System.out.println("Document not found.");
            return;
        }

        Path storedFile = documentPath(id);
        if (!Files.isRegularFile(storedFile, LinkOption.NOFOLLOW_LINKS)) {
            System.out.println("Stored document file is missing.");
            return;
        }

        String name = documents.getProperty("doc." + id + ".name", "document-" + id);
        Path destination = chooseSaveLocation(name);
        if (destination == null) {
            System.out.println("Download cancelled.");
            return;
        }

        try {
            if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
                System.out.println("Destination already exists. Choose a different name.");
                return;
            }
            Files.copy(storedFile, destination);
            System.out.println("Downloaded to: " + destination.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Download failed: " + e.getMessage());
        }
    }

    private void deleteDocument() {
        int id = readInteger("Document ID to delete: ");
        if (!ownsDocument(id)) {
            System.out.println("Document not found.");
            return;
        }

        Path storedFile = documentPath(id);
        try {
            Files.deleteIfExists(storedFile);
            removeDocumentMetadata(documents, id);
            saveDocuments();
            System.out.println("Document deleted.");
        } catch (IOException e) {
            System.out.println("Delete failed: " + e.getMessage());
        }
    }

    private boolean ownsDocument(int id) {
        return id > 0 && currentUser.equals(documents.getProperty("doc." + id + ".owner"));
    }

    private List<Integer> getOwnedDocumentIds() {
        List<Integer> ids = new ArrayList<>();
        for (String key : documents.stringPropertyNames()) {
            if (key.startsWith("doc.") && key.endsWith(".owner")
                    && currentUser.equals(documents.getProperty(key))) {
                String number = key.substring(4, key.length() - 6);
                try {
                    ids.add(Integer.parseInt(number));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed metadata entries.
                }
            }
        }
        ids.sort(Integer::compareTo);
        return ids;
    }

    private int nextDocumentId() {
        int max = 0;
        for (String key : documents.stringPropertyNames()) {
            if (key.startsWith("doc.") && key.endsWith(".owner")) {
                String number = key.substring(4, key.length() - 6);
                try {
                    max = Math.max(max, Integer.parseInt(number));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed metadata entries.
                }
            }
        }
        return max + 1;
    }

    private static Path documentPath(int id) {
        return DOCUMENTS_DIR.resolve(id + ".blob").normalize();
    }

    private Path chooseFile(boolean save) {
        try {
            JFileChooser chooser = new JFileChooser();
            int result = save ? chooser.showSaveDialog(null) : chooser.showOpenDialog(null);
            return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile().toPath() : null;
        } catch (java.awt.HeadlessException e) {
            System.out.println("A graphical desktop is required for file selection.");
            return null;
        }
    }

    private Path chooseSaveLocation(String name) {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File(name));
            int result = chooser.showSaveDialog(null);
            return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile().toPath() : null;
        } catch (java.awt.HeadlessException e) {
            System.out.println("A graphical desktop is required for file download.");
            return null;
        }
    }

    private static boolean isValidUsernameInput(String username) {
        return isValidUsername(username);
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private char[] readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] value = console.readPassword("%s", prompt);
            return value == null ? new char[0] : value;
        }
        System.out.print(prompt + "(input may be visible): ");
        return scanner.nextLine().toCharArray();
    }

    private void printMenu() {
        System.out.println("\n========== DMS MENU ==========");
        System.out.println("1. Upload Document");
        System.out.println("2. View My Documents");
        System.out.println("3. Download Document");
        System.out.println("4. Delete Document");
        System.out.println("5. Logout");
    }
}
