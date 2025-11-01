package uk.ac.ucl.comp0010.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;

/**
 * A repository manages Registration.
 */
public interface RegistrationRepository extends CrudRepository<Registration, Long> {

  List<Registration> findByStudent(Account student);

  List<Registration> findByModule(Module module);

  Registration findByStudentAndModule(@Param("student") Account student,
      @Param("module") Module module);

}
