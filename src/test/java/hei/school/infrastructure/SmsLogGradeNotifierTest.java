package hei.school.infrastructure;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import hei.school.application.GradePublished;

class SmsLogGradeNotifierTest {

    private static GradePublished event(String phone) {
        return new GradePublished("Alice", "alice@etu.kilasy.test", phone, "Tri à bulles", 14.4, null);
    }

    @Test
    void acceptsValidNumber() {
        assertDoesNotThrow(() -> new SmsLogGradeNotifier().send(event("+261 34 00 000 01")));
    }

    @Test
    void skipsMissingNumber() {
        assertDoesNotThrow(() -> new SmsLogGradeNotifier().send(event(null)));
        assertDoesNotThrow(() -> new SmsLogGradeNotifier().send(event("   ")));
    }

    @Test
    void rejectsInvalidNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> new SmsLogGradeNotifier().send(event("+261 31 00 000 01")));
    }
}
