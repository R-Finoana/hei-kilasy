package hei.school;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.ApplicationException;
import hei.school.application.SubmissionService;

@RestController
public class SubmissionController {

    private final SubmissionService service;

    public SubmissionController(SubmissionService service) {
        this.service = service;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<?> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            throw ApplicationException.validation("studentId est obligatoire");
        }
        SubmissionService.SubmissionCreation creation = service.submit(new SubmissionService.SubmitCommand(
                id, ((Number) body.get("studentId")).longValue(),
                (String) body.get("content"), (String) body.get("repoUrl")));

        Map<String, Object> result = new HashMap<>();
        result.put("id", creation.id());
        result.put("submittedAt", creation.submittedAt());
        result.put("late", creation.late());
        result.put("message", creation.late() ? "Soumission enregistrée, mais en retard"
                : "Soumission enregistrée");
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        SubmissionService.SubmissionView view = service.get(id);

        Map<String, Object> result = new HashMap<>();
        result.put("id", view.id());
        result.put("exercise", view.exercise());
        result.put("studentId", view.studentId());
        result.put("content", view.content());
        result.put("repoUrl", view.repoUrl());
        result.put("submittedAt", view.submittedAt());
        result.put("late", view.late());
        if (view.rawPoints() != null) {
            result.put("rawPoints", view.rawPoints());
            result.put("grade", view.grade());
            result.put("feedback", view.feedback());
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<?> grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("points") == null) {
            throw ApplicationException.validation("points est obligatoire");
        }
        SubmissionService.GradeResult result = service.grade(new SubmissionService.GradeCommand(
                id, BigDecimal.valueOf(((Number) body.get("points")).doubleValue()), (String) body.get("feedback")));

        Map<String, Object> response = new HashMap<>();
        response.put("id", result.id());
        response.put("rawPoints", result.rawPoints());
        response.put("maxPoints", result.maxPoints());
        response.put("grade", result.grade());
        response.put("late", result.late());
        response.put("feedback", result.feedback());
        return ResponseEntity.ok(response);
    }
}
