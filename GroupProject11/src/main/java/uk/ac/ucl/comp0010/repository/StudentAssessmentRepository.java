package uk.ac.ucl.comp0010.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;

/**
 * A repository manages StudentAssessment.
 */
public interface StudentAssessmentRepository extends CrudRepository<StudentAssessment, Long> {

  List<StudentAssessment> findAllByRegistrationAndAssessment(
      @Param("registration") Registration registration,
      @Param("assessment") Assessment assessment);

  List<StudentAssessment> findAllByRegistration(Registration registration);

  List<StudentAssessment> findAllByAssessment(Assessment assessment);
}
