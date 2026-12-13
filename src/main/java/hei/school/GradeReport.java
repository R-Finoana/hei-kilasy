package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Grade transcript of a student.
 */
@Component
public class GradeReport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private GradeCalculator gradeCalculator;

    @Autowired
    private ExerciseTimingService timingService;

    public Map<String, Object> build(long studentId) {
        List<Map<String, Object>> students = jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", studentId);
        if (students.isEmpty()) {
            return null;
        }
        Map<String, Object> student = students.get(0);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT e.title, e.deadline, e.duration_minutes, e.max_points, es.started_at, "
                        + "s.id AS submission_id, s.submitted_at, s.raw_points, s.feedback "
                        + "FROM exercise e "
                        + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                        + "LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "ORDER BY e.deadline NULLS LAST, e.title",
                studentId, studentId);

        LocalDateTime now = gradeCalculator.now();
        List<Map<String, Object>> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;
        for (Map<String, Object> row : rows) {
            Map<String, Object> line = new LinkedHashMap<>();
            Date deadlineValue = (Date) row.get("deadline");
            LocalDate deadline = deadlineValue == null ? null : deadlineValue.toLocalDate();
            Timestamp startedValue = (Timestamp) row.get("started_at");
            LocalDateTime startedAt = startedValue == null ? null : startedValue.toLocalDateTime();
            Integer durationMinutes = timingService.durationMinutes(row);
            LocalDateTime endsAt = timingService.endsAt(startedAt, durationMinutes);
            LocalDate effectiveDeadline = timingService.effectiveDeadline(row, startedAt, now);

            line.put("exercise", row.get("title"));
            line.put("deadline", deadline);
            line.put("effectiveDeadline", effectiveDeadline);
            if (durationMinutes != null) {
                line.put("durationMinutes", durationMinutes);
                line.put("endsAt", endsAt);
                line.put("startedAt", startedAt);
            }

            if (row.get("submission_id") == null) {
                if (durationMinutes != null) {
                    if (startedAt != null) {
                        line.put("usedMinutes", timingService.usedMinutes(startedAt, now));
                    }
                    if (endsAt != null && now.isAfter(endsAt)) {
                        line.put("status", "DÉLAI DÉPASSÉ");
                    } else {
                        line.put("status", startedAt == null ? "À RENDRE" : "EN COURS");
                    }
                } else if (deadline != null && deadline.isBefore(gradeCalculator.today())) {
                    line.put("status", "NON RENDU");
                } else {
                    line.put("status", "À RENDRE");
                }
                line.put("grade", null);
            } else {
                LocalDateTime submittedAt = ((Timestamp) row.get("submitted_at")).toLocalDateTime();
                int daysLate = gradeCalculator.lateDays(submittedAt, effectiveDeadline);
                line.put("submittedAt", submittedAt);
                line.put("late", daysLate > 0);
                line.put("lateDays", daysLate);
                if (startedAt != null) {
                    line.put("usedMinutes", timingService.usedMinutes(startedAt, submittedAt));
                }
                if (row.get("raw_points") == null) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal raw = (BigDecimal) row.get("raw_points");
                    BigDecimal max = (BigDecimal) row.get("max_points");
                    BigDecimal grade = gradeCalculator.penalizedGrade(raw, max, submittedAt, effectiveDeadline);
                    line.put("status", "CORRIGÉ");
                    line.put("rawPoints", raw);
                    line.put("grade", grade);
                    line.put("feedback", row.get("feedback"));
                    total = total.add(grade);
                    graded++;
                }
            }
            lines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.get("reference"));
        report.put("student", student.get("full_name"));
        report.put("email", student.get("email"));
        report.put("cohort", student.get("cohort"));
        report.put("exercises", lines);
        report.put("average", graded == 0 ? null : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
        return report;
    }
}
