package uk.ac.ucl.comp0010.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;

/**
 * A repository manages Assessment.
 */
public interface CourseRepository extends CrudRepository<Course, String> {
}
