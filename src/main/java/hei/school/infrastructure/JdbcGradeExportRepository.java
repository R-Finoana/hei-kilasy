package hei.school.infrastructure;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.application.GradeExportRepository;

@Repository
public class JdbcGradeExportRepository implements GradeExportRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcGradeExportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Row> findRows() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT st.reference, st.full_name, st.email, st.cohort, e.title, e.deadline, e.duration_minutes, s.submitted_at, s.raw_points, e.max_points "
                        + "FROM submission s JOIN student st ON st.id = s.student_id JOIN exercise e ON e.id = s.exercise_id "
                        + "ORDER BY st.full_name, e.deadline");
        return rows.stream().map(this::toRow).toList();
    }

    private Row toRow(Map<String, Object> row) {
        Date deadline = (Date) row.get("deadline");
        return new Row(
                (String) row.get("reference"),
                (String) row.get("full_name"),
                (String) row.get("email"),
                (String) row.get("cohort"),
                (String) row.get("title"),
                deadline == null ? null : deadline.toLocalDate(),
                (Integer) row.get("duration_minutes"),
                ((Timestamp) row.get("submitted_at")).toLocalDateTime(),
                (BigDecimal) row.get("raw_points"),
                (BigDecimal) row.get("max_points"));
    }
}
