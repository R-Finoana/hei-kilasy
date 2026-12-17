package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public interface SubmissionRepository {

    boolean existsFor(long exerciseId, long studentId);

    long create(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt);

    Optional<Submission> find(long id);

    void saveGrade(long id, BigDecimal points, String feedback);

    record Submission(long id, long studentId, String content, String repoUrl, LocalDateTime submittedAt,
                      BigDecimal rawPoints, String feedback, String exerciseTitle, BigDecimal maxPoints,
                      LocalDate deadline, Integer durationMinutes, String studentName, String email, String phone) {
    }
}
