package hei.school;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.ApplicationException;
import hei.school.application.ExerciseService;

@RestController
public class ExerciseController {

    private final ExerciseService service;

    public ExerciseController(ExerciseService service) {
        this.service = service;
    }

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return service.list();
    }

    @GetMapping("/exercises/{id}")
    public Exercise get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        LocalDate deadline = null;
        if (body.get("deadline") != null) {
            try {
                deadline = LocalDate.parse((String) body.get("deadline"));
            } catch (Exception ex) {
                throw ApplicationException.validation("L'échéance doit être au format AAAA-MM-JJ");
            }
        }
        Integer durationMinutes = body.get("durationMinutes") == null ? null
                : ((Number) body.get("durationMinutes")).intValue();
        double maxPoints = body.get("maxPoints") == null ? 20
                : ((Number) body.get("maxPoints")).doubleValue();
        long teacherId = body.get("teacherId") == null ? 1
                : ((Number) body.get("teacherId")).longValue();

        ExerciseService.CreatedExercise created = service.create(new ExerciseService.CreateExerciseCommand(
                teacherId, title, (String) body.get("description"), maxPoints, deadline, durationMinutes));

        Map<String, Object> result = new HashMap<>();
        result.put("id", created.id());
        result.put("title", created.title());
        result.put("maxPoints", created.maxPoints());
        result.put("deadline", created.deadline());
        result.put("durationMinutes", created.durationMinutes());
        return ResponseEntity.status(201).body(result);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            throw ApplicationException.validation("studentId est obligatoire");
        }
        ExerciseService.StartedExercise started = service.start(new ExerciseService.StartExerciseCommand(
                id, ((Number) body.get("studentId")).longValue()));

        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", started.exerciseId());
        result.put("studentId", started.studentId());
        result.put("startedAt", started.startedAt());
        result.put("durationMinutes", started.durationMinutes());
        result.put("endsAt", started.endsAt());
        return ResponseEntity.status(started.created() ? 201 : 200).body(result);
    }
}
