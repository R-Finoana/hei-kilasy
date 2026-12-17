package hei.school.application;

import java.util.Map;
import java.util.Optional;

public interface StudentRepository extends StudentExistence, StudentCatalog {

    Optional<Map<String, Object>> findById(long id);
}
