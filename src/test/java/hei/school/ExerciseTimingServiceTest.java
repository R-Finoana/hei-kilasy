package hei.school;

import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExerciseTimingServiceTest {

    private final ExerciseTimingService service = new ExerciseTimingService(null, null);

    @Test
    void endsAtAddsDurationToStart() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 29, 10, 0);
        assertEquals(LocalDateTime.of(2026, 11, 29, 11, 30), service.endsAt(start, 90));
        assertNull(service.endsAt(null, 90));
        assertNull(service.endsAt(start, null));
    }

    @Test
    void effectiveDeadlineUsesExplicitDeadlineWhenPresent() {
        Map<String, Object> exercise = new HashMap<>();
        exercise.put("deadline", Date.valueOf("2027-01-15"));
        exercise.put("duration_minutes", 45);
        LocalDateTime start = LocalDateTime.of(2026, 11, 29, 10, 0);
        assertEquals(Date.valueOf("2027-01-15").toLocalDate(),
                service.effectiveDeadline(exercise, start, start.plusMinutes(200)));
    }

    @Test
    void effectiveDeadlineUsesDurationWhenDeadlineIsAbsent() {
        Map<String, Object> exercise = new HashMap<>();
        exercise.put("duration_minutes", 90);
        LocalDateTime start = LocalDateTime.of(2026, 11, 29, 23, 0);
        assertEquals(start.toLocalDate().plusDays(1), service.effectiveDeadline(exercise, start, start.plusMinutes(200)));
        assertEquals(LocalDateTime.of(2026, 11, 30, 0, 30), service.endsAt(start, 90));
    }

    @Test
    void usedMinutesMeasuresElapsedTime() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 29, 10, 0);
        assertEquals(17L, service.usedMinutes(start, start.plusMinutes(17)));
        assertNull(service.usedMinutes(null, start));
        assertNull(service.usedMinutes(start, null));
    }

    @Test
    void durationMinutesComesFromExerciseRow() {
        Map<String, Object> exercise = new HashMap<>();
        exercise.put("duration_minutes", 90);
        assertEquals(90, service.durationMinutes(exercise));
        assertNull(service.durationMinutes(new HashMap<>()));
    }
}
