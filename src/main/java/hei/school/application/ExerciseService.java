package hei.school.application;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import hei.school.Exercise;

@Service
public class ExerciseService {

    private final ExerciseRepository exercises;
    private final StudentRepository students;

    public ExerciseService(ExerciseRepository exercises, StudentRepository students) {
        this.exercises = exercises;
        this.students = students;
    }

    public List<Exercise> list() {
        return exercises.findAll();
    }

    public Exercise get(long id) {
        return exercises.findById(id)
                .orElseThrow(() -> ApplicationException.notFound("Exercice introuvable"));
    }

    public CreatedExercise create(CreateExerciseCommand command) {
        if (command.title() == null || command.title().trim().isEmpty()) {
            throw ApplicationException.validation("Le titre est obligatoire");
        }
        if (command.deadline() == null && command.durationMinutes() == null) {
            throw ApplicationException.validation("L'échéance doit être dans le futur ou une durée doit être fournie");
        }
        if (command.deadline() != null && command.deadline().isBefore(LocalDate.now())) {
            throw ApplicationException.validation("L'échéance doit être dans le futur");
        }
        if (command.durationMinutes() != null && command.durationMinutes() <= 0) {
            throw ApplicationException.validation("La durée doit être positive");
        }
        if (command.maxPoints() <= 0) {
            throw ApplicationException.validation("Le barème doit être positif");
        }

        long id = exercises.create(command.teacherId(), command.title(), command.description(),
                command.maxPoints(), command.deadline(), command.durationMinutes());
        return new CreatedExercise(id, command.title(), command.maxPoints(),
                command.deadline(), command.durationMinutes());
    }

    public StartedExercise start(StartExerciseCommand command) {
        Exercise exercise = get(command.exerciseId());
        if (!exercise.window().isTimed()) {
            throw ApplicationException.validation("Cet exercice n'est pas minuté");
        }
        if (!students.exists(command.studentId())) {
            throw ApplicationException.notFound("Étudiant introuvable");
        }

        Optional<LocalDateTime> alreadyStarted = exercises.findStart(command.exerciseId(), command.studentId());
        LocalDateTime startedAt = alreadyStarted.orElseGet(LocalDateTime::now);
        boolean created = alreadyStarted.isEmpty();
        if (created) {
            exercises.start(command.exerciseId(), command.studentId(), startedAt);
        }
        return new StartedExercise(command.exerciseId(), command.studentId(), startedAt,
                exercise.getDurationMinutes(), exercise.window().endsAt(startedAt), created);
    }

    public record CreateExerciseCommand(long teacherId, String title, String description, double maxPoints,
                                        LocalDate deadline, Integer durationMinutes) {
    }

    public record StartExerciseCommand(long exerciseId, long studentId) {
    }

    public record CreatedExercise(long id, String title, double maxPoints, LocalDate deadline,
                                  Integer durationMinutes) {
    }

    public record StartedExercise(long exerciseId, long studentId, LocalDateTime startedAt,
                                  Integer durationMinutes, LocalDateTime endsAt, boolean created) {
    }
}
