package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TranscriptRepository {

    Optional<Student> findStudent(long id);

    List<ExerciseRow> findRows(long studentId);

    record Student(String reference, String fullName, String email, String cohort) {
    }

    record ExerciseRow(String title, LocalDate deadline, Integer durationMinutes, BigDecimal maxPoints,
                       Long submissionId, LocalDateTime submittedAt, BigDecimal rawPoints, String feedback,
                       LocalDateTime startedAt) {
    }
}
