package hei.school.application;

import java.util.List;

import org.springframework.stereotype.Service;

import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;

@Service
public class GradeExportService {

    private final GradeExportRepository repository;

    public GradeExportService(GradeExportRepository repository) {
        this.repository = repository;
    }

    public List<Line> export() {
        return repository.findRows().stream().map(this::toLine).toList();
    }

    private Line toLine(GradeExportRepository.Row row) {
        SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
        String grade = row.rawPoints() == null ? ""
                : GradeRules.penalizedGrade(row.rawPoints(), row.maxPoints(), window, row.submittedAt())
                        .toPlainString().replace('.', ',');
        return new Line(row.reference(), row.student(), row.email(), row.cohort(), row.title(),
                window.hasDeadline() ? window.deadline().toString() : "", row.submittedAt().toString(),
                window.isLate(row.submittedAt()) ? "oui" : "non", grade);
    }

    public record Line(String reference, String student, String email, String cohort, String title,
                       String deadline, String submittedAt, String late, String grade) {
    }
}
