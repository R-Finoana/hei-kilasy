package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import hei.school.Exercise;
import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;

@Service
public class SubmissionService {

    private final SubmissionRepository submissions;
    private final ExerciseRepository exercises;
    private final StudentRepository students;
    private final GradeNotifications gradeNotifications;

    public SubmissionService(SubmissionRepository submissions, ExerciseRepository exercises,
                             StudentRepository students, GradeNotifications gradeNotifications) {
        this.submissions = submissions;
        this.exercises = exercises;
        this.students = students;
        this.gradeNotifications = gradeNotifications;
    }

    public SubmissionCreation submit(SubmitCommand command) {
        if ((command.content() == null || command.content().isBlank())
                && (command.repoUrl() == null || command.repoUrl().isBlank())) {
            throw ApplicationException.validation("Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (command.repoUrl() != null && !command.repoUrl().isBlank()
                && !command.repoUrl().startsWith("https://github.com/")) {
            throw ApplicationException.validation("Le lien doit pointer vers GitHub");
        }

        Exercise exercise = exercises.findById(command.exerciseId())
                .orElseThrow(() -> ApplicationException.notFound("Exercice introuvable"));
        if (!students.exists(command.studentId())) {
            throw ApplicationException.notFound("Étudiant introuvable");
        }
        if (submissions.existsFor(command.exerciseId(), command.studentId())) {
            throw ApplicationException.conflict("Cet étudiant a déjà soumis cet exercice");
        }

        SubmissionWindow window = exercise.window();
        LocalDateTime now = LocalDateTime.now();
        if (window.isTimed()) {
            Optional<LocalDateTime> startedAt = exercises.findStart(command.exerciseId(), command.studentId());
            if (startedAt.isEmpty()) {
                throw ApplicationException.unprocessable("Cet exercice est minuté : démarrez-le avec POST /exercises/"
                        + command.exerciseId() + "/start avant de soumettre");
            }
            if (window.isTimeOver(startedAt.get(), now)) {
                throw ApplicationException.unprocessable("Temps écoulé : l'exercice durait "
                        + window.durationMinutes() + " minutes et a été démarré à " + startedAt.get());
            }
        }

        boolean late = window.isLate(now);
        long id = submissions.create(command.exerciseId(), command.studentId(), command.content(),
                command.repoUrl(), now);
        return new SubmissionCreation(id, now, late);
    }

    public SubmissionView get(long id) {
        SubmissionRepository.Submission row = submissions.find(id)
                .orElseThrow(() -> ApplicationException.notFound("Soumission introuvable"));
        SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
        BigDecimal raw = row.rawPoints();
        Double grade = raw == null ? null
                : GradeRules.penalizedGrade(raw, row.maxPoints(), window, row.submittedAt()).doubleValue();
        return new SubmissionView(row.id(), row.exerciseTitle(), row.studentId(), row.content(), row.repoUrl(),
                row.submittedAt(), window.isLate(row.submittedAt()), raw == null ? null : raw.doubleValue(),
                grade, row.feedback());
    }

    public GradeResult grade(GradeCommand command) {
        if (command.points() == null) {
            throw ApplicationException.validation("points est obligatoire");
        }

        SubmissionRepository.Submission row = submissions.find(command.id())
                .orElseThrow(() -> ApplicationException.notFound("Soumission introuvable"));
        double max = row.maxPoints().doubleValue();
        double points = command.points().doubleValue();
        if (points < 0 || points > max) {
            throw ApplicationException.validation("Les points doivent être entre 0 et " + max);
        }

        submissions.saveGrade(command.id(), command.points(), command.feedback());

        SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
        double grade = GradeRules.penalizedGrade(command.points(), row.maxPoints(), window, row.submittedAt())
                .doubleValue();
        gradeNotifications.publish(new GradePublished(row.studentName(), row.email(), row.phone(),
                row.exerciseTitle(), grade, command.feedback()));

        return new GradeResult(command.id(), points, max, grade, window.isLate(row.submittedAt()),
                command.feedback());
    }

    public record SubmitCommand(long exerciseId, long studentId, String content, String repoUrl) {
    }

    public record GradeCommand(long id, BigDecimal points, String feedback) {
    }

    public record SubmissionCreation(long id, LocalDateTime submittedAt, boolean late) {
    }

    public record SubmissionView(long id, String exercise, long studentId, String content, String repoUrl,
                                 LocalDateTime submittedAt, boolean late, Double rawPoints,
                                 Double grade, String feedback) {
    }

    public record GradeResult(long id, double rawPoints, double maxPoints, double grade,
                              boolean late, String feedback) {
    }
}
