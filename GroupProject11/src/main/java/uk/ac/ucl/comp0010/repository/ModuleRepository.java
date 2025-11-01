package uk.ac.ucl.comp0010.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;

/**
 * A repository manages Module.
 */
public interface ModuleRepository extends CrudRepository<Module, String> {

  Optional<Module> findByCode(String string);

  void deleteByCode(String string);

  List<Module> findByCourseName(Course course);

  List<Module> findByModuleLead(Account moduleLead);
}
