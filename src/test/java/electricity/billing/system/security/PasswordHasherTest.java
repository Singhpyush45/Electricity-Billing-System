package electricity.billing.system.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashesAndVerifiesWithUniqueSalt() {
        String h1 = PasswordHasher.hash("Secret@123");
        String h2 = PasswordHasher.hash("Secret@123");
        assertNotEquals("Secret@123", h1);
        assertNotEquals(h1, h2);
        assertTrue(PasswordHasher.verify("Secret@123", h1));
        assertFalse(PasswordHasher.verify("WrongPass", h1));
        assertFalse(PasswordHasher.verify("Secret@123", "Secret@123"));
    }
}