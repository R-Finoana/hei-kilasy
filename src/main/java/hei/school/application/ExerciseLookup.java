package hei.school.application;

import java.time.LocalDateTime;
import java.util.Optional;

import hei.school.Exercise;

public interface ExerciseLookup {

    Optional<Exercise> findById(long id);

    Optional<LocalDateTime> findStart(long exerciseId, long studentId);
}
