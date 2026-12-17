package hei.school.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PhoneNumberTest {

    @Test
    void normalizesSeparators() {
        assertEquals("+261340000001", new PhoneNumber("+261 34 00 000 01").value());
        assertEquals("+261340000002", new PhoneNumber("+261-34-00-000-02").value());
        assertEquals("+261340000003", new PhoneNumber("+261.34.00.000.03").value());
    }

    @Test
    void acceptsCurrentMadagascarPrefixes() {
        for (int prefix = 2; prefix <= 8; prefix++) {
            String number = "+2613" + prefix + "0000000";
            assertEquals(number, new PhoneNumber(number).value());
        }
    }

    @Test
    void rejectsMissingOrInvalidNumbers() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(null));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(""));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("   "));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("+2613100000000"));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("+2613900000000"));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("+2613400000"));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("+33612345678"));
    }
}
