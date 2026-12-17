package hei.school.infrastructure;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.application.TranscriptRepository;

@Repository
public class JdbcTranscriptRepository implements TranscriptRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTranscriptRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Student> findStudent(long id) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", id);
        return rows.stream().findFirst().map(row -> new Student(
                (String) row.get("reference"),
                (String) row.get("full_name"),
                (String) row.get("email"),
                (String) row.get("cohort")));
    }

    @Override
    public List<ExerciseRow> findRows(long studentId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT e.title, e.deadline, e.duration_minutes, e.max_points, s.id AS submission_id, s.submitted_at, s.raw_points, s.feedback, es.started_at "
                        + "FROM exercise e LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                        + "ORDER BY e.deadline",
                studentId, studentId);
        return rows.stream().map(this::toRow).toList();
    }

    private ExerciseRow toRow(Map<String, Object> row) {
        Date deadline = (Date) row.get("deadline");
        Timestamp submittedAt = (Timestamp) row.get("submitted_at");
        Timestamp startedAt = (Timestamp) row.get("started_at");
        Object submissionId = row.get("submission_id");
        return new ExerciseRow(
                (String) row.get("title"),
                deadline == null ? null : deadline.toLocalDate(),
                (Integer) row.get("duration_minutes"),
                (BigDecimal) row.get("max_points"),
                submissionId == null ? null : ((Number) submissionId).longValue(),
                submittedAt == null ? null : submittedAt.toLocalDateTime(),
                (BigDecimal) row.get("raw_points"),
                (String) row.get("feedback"),
                startedAt == null ? null : startedAt.toLocalDateTime());
    }
}
