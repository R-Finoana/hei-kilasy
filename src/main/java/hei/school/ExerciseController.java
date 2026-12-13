package hei.school;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExerciseController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private GradeCalculator gradeCalculator;

    @Autowired
    private ExerciseTimingService timingService;

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline NULLS LAST, title",
                (rs, i) -> toExercise(rs));
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        List<Exercise> found = jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?",
                (rs, i) -> toExercise(rs), id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
        }
        return ResponseEntity.ok(found.get(0));
    }

    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le titre est obligatoire"));
        }

        Object deadlineRaw = body.get("deadline");
        Object durationRaw = body.get("duration");
        if (durationRaw == null) {
            durationRaw = body.get("durationMinutes");
        }
        if (deadlineRaw == null && durationRaw == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Il faut une échéance ou une durée"));
        }

        LocalDate deadline = null;
        if (deadlineRaw != null) {
            try {
                deadline = LocalDate.parse((String) deadlineRaw);
            } catch (Exception ex) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "L'échéance doit être au format AAAA-MM-JJ"));
            }
            if (deadline.isBefore(gradeCalculator.today())) {
                return ResponseEntity.badRequest().body(Map.of("error", "L'échéance doit être dans le futur"));
            }
        }

        Integer durationMinutes = null;
        if (durationRaw != null) {
            try {
                durationMinutes = DurationParser.parse(durationRaw);
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
            }
        }

        double maxPoints = 20;
        if (body.get("maxPoints") != null) {
            maxPoints = ((Number) body.get("maxPoints")).doubleValue();
        }
        if (maxPoints <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le barème doit être positif"));
        }
        // TODO: get the logged-in teacher once authentication exists
        long teacherId = 1;
        if (body.get("teacherId") != null) {
            teacherId = ((Number) body.get("teacherId")).longValue();
        }

        jdbcTemplate.update(
                "INSERT INTO exercise (teacher_id, title, description, max_points, duration_minutes, deadline) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                teacherId, title, body.get("description"), maxPoints, durationMinutes,
                deadline == null ? null : Date.valueOf(deadline));
        Long id = jdbcTemplate.queryForObject("SELECT max(id) FROM exercise", Long.class);

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", title);
        result.put("maxPoints", maxPoints);
        result.put("durationMinutes", durationMinutes);
        result.put("deadline", deadline);
        System.out.println("Nouvel exercice créé : " + title + " (id " + id + ")");
        return ResponseEntity.status(201).body(result);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "studentId est obligatoire"));
        }
        long studentId = ((Number) body.get("studentId")).longValue();

        List<Map<String, Object>> exercises = jdbcTemplate.queryForList(
                "SELECT duration_minutes FROM exercise WHERE id = ?", id);
        if (exercises.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
        }
        Integer durationMinutes = timingService.durationMinutes(exercises.get(0));
        if (durationMinutes == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cet exercice n'est pas minuté"));
        }

        List<Map<String, Object>> students = jdbcTemplate.queryForList("SELECT id FROM student WHERE id = ?", studentId);
        if (students.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Étudiant introuvable"));
        }

        LocalDateTime startedAt = timingService.start(id, studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", id);
        result.put("studentId", studentId);
        result.put("durationMinutes", durationMinutes);
        result.put("startedAt", startedAt);
        result.put("endsAt", startedAt.plusMinutes(durationMinutes));
        return ResponseEntity.ok(result);
    }

    private Exercise toExercise(ResultSet rs) throws SQLException {
        Exercise exercise = new Exercise();
        exercise.setId(rs.getLong("id"));
        exercise.setTeacherId(rs.getLong("teacher_id"));
        exercise.setTitle(rs.getString("title"));
        exercise.setDescription(rs.getString("description"));
        exercise.setMaxPoints(rs.getDouble("max_points"));
        exercise.setDurationMinutes(rs.getObject("duration_minutes", Integer.class));
        Date deadline = rs.getDate("deadline");
        exercise.setDeadline(deadline == null ? null : deadline.toLocalDate());
        return exercise;
    }
}
