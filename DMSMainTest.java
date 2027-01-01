import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Properties;

/** Lightweight dependency-free checks for the DMS core helpers. */
public class DMSMainTest {
    public static void main(String[] args) throws Exception {
        testUsernameValidation();
        testPasswordHashing();
        testDocumentMetadataRemoval();
        System.out.println("All DMS tests passed.");
    }

    private static void testUsernameValidation() {
        check(DMSMain.isValidUsername("uzair_123"), "valid username rejected");
        check(!DMSMain.isValidUsername("ab"), "short username accepted");
        check(!DMSMain.isValidUsername("../admin"), "unsafe username accepted");
        check(!DMSMain.isValidUsername("user name"), "space in username accepted");
    }

    private static void testPasswordHashing() throws Exception {
        char[] password = "correct-horse-battery".toCharArray();
        byte[] salt = new byte[16];
        Arrays.fill(salt, (byte) 7);

        byte[] first = DMSMain.hashPassword(password, salt);
        byte[] second = DMSMain.hashPassword(password, salt);
        check(first.length == 32, "password hash should be 256 bits");
        check(MessageDigest.isEqual(first, second), "same password and salt should produce same hash");

        byte[] differentSalt = new byte[16];
        Arrays.fill(differentSalt, (byte) 8);
        byte[] salted = DMSMain.hashPassword(password, differentSalt);
        check(!MessageDigest.isEqual(first, salted), "different salts should produce different hashes");

        char[] otherPassword = "different-password".toCharArray();
        byte[] other = DMSMain.hashPassword(otherPassword, salt);
        check(!MessageDigest.isEqual(first, other), "different passwords produced same hash");
        Arrays.fill(password, (char) 0);
        Arrays.fill(otherPassword, (char) 0);
    }

    private static void testDocumentMetadataRemoval() {
        Properties metadata = new Properties();
        metadata.setProperty("doc.7.name", "report.pdf");
        metadata.setProperty("doc.7.owner", "uzair");
        metadata.setProperty("doc.7.size", "1024");
        metadata.setProperty("doc.7.uploadedAt", "2027-01-01T00:00:00Z");
        metadata.setProperty("doc.8.name", "notes.txt");
        metadata.setProperty("doc.8.owner", "another-user");

        DMSMain.removeDocumentMetadata(metadata, 7);

        check(!metadata.containsKey("doc.7.name"), "document name metadata was not removed");
        check(!metadata.containsKey("doc.7.owner"), "document owner metadata was not removed");
        check(!metadata.containsKey("doc.7.size"), "document size metadata was not removed");
        check(!metadata.containsKey("doc.7.uploadedAt"), "document timestamp metadata was not removed");
        check("notes.txt".equals(metadata.getProperty("doc.8.name")),
                "removing one document changed another document");
        check("another-user".equals(metadata.getProperty("doc.8.owner")),
                "another document owner metadata was changed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
