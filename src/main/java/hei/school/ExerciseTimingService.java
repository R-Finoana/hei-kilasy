package hei.school;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ExerciseTimingService {

    private final JdbcTemplate jdbcTemplate;
    private final GradeCalculator gradeCalculator;

    public ExerciseTimingService(JdbcTemplate jdbcTemplate, GradeCalculator gradeCalculator) {
        this.jdbcTemplate = jdbcTemplate;
        this.gradeCalculator = gradeCalculator;
    }

    public LocalDateTime start(long exerciseId, long studentId) {
        LocalDateTime now = gradeCalculator.now();
        jdbcTemplate.update(
                "INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?) "
                        + "ON CONFLICT (exercise_id, student_id) DO NOTHING",
                exerciseId, studentId, Timestamp.valueOf(now));
        return startedAt(exerciseId, studentId);
    }

    public LocalDateTime startedAt(long exerciseId, long studentId) {
        List<Timestamp> rows = jdbcTemplate.query(
                "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?",
                (rs, i) -> rs.getTimestamp("started_at"), exerciseId, studentId);
        return rows.isEmpty() ? null : rows.get(0).toLocalDateTime();
    }

    public Integer durationMinutes(Map<String, Object> exercise) {
        Object value = exercise.get("duration_minutes");
        return value == null ? null : ((Number) value).intValue();
    }

    public LocalDateTime endsAt(LocalDateTime startedAt, Integer durationMinutes) {
        if (startedAt == null || durationMinutes == null) {
            return null;
        }
        return startedAt.plusMinutes(durationMinutes);
    }

    public LocalDate effectiveDeadline(Map<String, Object> exercise, LocalDateTime startedAt, LocalDateTime reference) {
        Object value = exercise.get("deadline");
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        Integer durationMinutes = durationMinutes(exercise);
        if (durationMinutes != null && startedAt != null) {
            return startedAt.plusMinutes(durationMinutes).toLocalDate();
        }
        return reference.toLocalDate();
    }

    public Long usedMinutes(LocalDateTime startedAt, LocalDateTime submittedAt) {
        if (startedAt == null || submittedAt == null) {
            return null;
        }
        return Duration.between(startedAt, submittedAt).toMinutes();
    }
}
