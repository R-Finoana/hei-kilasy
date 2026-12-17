package hei.school.application;

import java.util.List;
import java.util.Map;

public interface StudentRepository {

    boolean exists(long id);

    List<Map<String, Object>> findAll();

    java.util.Optional<Map<String, Object>> findById(long id);
}
