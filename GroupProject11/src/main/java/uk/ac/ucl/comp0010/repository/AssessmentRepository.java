package uk.ac.ucl.comp0010.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;

/**
 * A repository manages Assessment.
 */
public interface AssessmentRepository extends CrudRepository<Assessment, Long> {

  List<Assessment> findByModule(Module module);
}
