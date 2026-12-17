package hei.school.application;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import hei.school.Exercise;

/** Port: how the application reads and writes exercises and their start times. */
public interface ExerciseRepository extends ExerciseLookup {

    List<Exercise> findAll();

    long create(long teacherId, String title, String description, double maxPoints,
                LocalDate deadline, Integer durationMinutes);

    void start(long exerciseId, long studentId, LocalDateTime startedAt);
}
