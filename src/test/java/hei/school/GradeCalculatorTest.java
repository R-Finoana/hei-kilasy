package hei.school;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest
    @CsvSource({
            "16, 20, 2026-11-26T18:00:00, 2026-11-26, 16.0",
            "16, 20, 2026-11-27T02:00:00, 2026-11-26, 14.4",
            "16, 20, 2026-11-29T10:00:00, 2026-11-26, 11.2",
            "16, 20, 2026-12-04T15:00:00, 2026-11-26, 8.0",
            "16, 20, 2026-11-26T23:59:00, 2026-11-26, 16.0",
            "16, 20, 2026-11-27T00:00:00, 2026-11-26, 14.4",
            "16, 20, 2026-12-01T00:00:00, 2026-11-26, 8.0",
            "16, 20, 2026-12-02T00:00:00, 2026-11-26, 8.0",
            "8, 10, 2026-11-27T02:00:00, 2026-11-26, 14.4",
            "32, 40, 2026-11-29T10:00:00, 2026-11-26, 11.2",
            "0, 20, 2026-12-01T00:00:00, 2026-11-26, 0.0"
    })
    void penalizedGrade(String rawPoints, String maxPoints, String submittedAt, String deadline, String expected) {
        BigDecimal actual = calculator.penalizedGrade(
                new BigDecimal(rawPoints),
                new BigDecimal(maxPoints),
                LocalDateTime.parse(submittedAt),
                LocalDate.parse(deadline));
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                () -> "attendu " + expected + " mais obtenu " + actual);
    }
}
