package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface GradeExportRepository {

    List<Row> findRows();

    record Row(String reference, String student, String email, String cohort, String title,
               LocalDate deadline, Integer durationMinutes, LocalDateTime submittedAt,
               BigDecimal rawPoints, BigDecimal maxPoints) {
    }
}
