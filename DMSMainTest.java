import java.security.MessageDigest;
import java.util.Arrays;

/** Lightweight dependency-free checks for the DMS core helpers. */
public class DMSMainTest {
    public static void main(String[] args) throws Exception {
        testUsernameValidation();
        testPasswordHashing();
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

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
