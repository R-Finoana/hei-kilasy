package hei.school.infrastructure;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.application.StudentRepository;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcStudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean exists(long id) {
        Integer count = jdbcTemplate.queryForObject("SELECT count(*) FROM student WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public List<Map<String, Object>> findAll() {
        return jdbcTemplate.queryForList("SELECT id, reference, full_name, email, phone, cohort FROM student ORDER BY full_name");
    }

    @Override
    public Optional<Map<String, Object>> findById(long id) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", id);
        return rows.stream().findFirst();
    }
}
