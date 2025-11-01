package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import jakarta.persistence.EntityManager;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;

@DataJpaTest
public class ModuleRepositoryTest {

  @Autowired
  private ModuleRepository moduleRepository;

  @Autowired
  private EntityManager entityManager;

  @AfterEach
  void tearDown() {
    moduleRepository.deleteAll();
  }

  @BeforeEach
  void setUp() {
    moduleRepository.deleteAll();
  }

  @Test
  public void testSaveModule() {
    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    module.setMnc(false);

    moduleRepository.save(module);

    Optional<Module> retrievedModule = moduleRepository.findByCode("COMP0010");
    assertTrue(retrievedModule.isPresent());
    assertEquals("Software Engineering", retrievedModule.get().getName());
  }

  @Test
  public void testDeleteModule() {
    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    moduleRepository.save(module);

    moduleRepository.deleteByCode("COMP0010");

    assertFalse(moduleRepository.findByCode("COMP0010").isPresent());
  }

  @Test
  public void testSaveModuleWithName() {
    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");

    moduleRepository.save(module);

    String moduleName = moduleRepository.findByCode("COMP0010").get().getName();
    assertEquals("Software Engineering", moduleName);
  }

  @Test
  public void testGetAllModules() {
    Module module1 = new Module();
    module1.setCode("COMP0010");
    module1.setName("Software Engineering");
    moduleRepository.save(module1);

    Module module2 = new Module();
    module2.setCode("COMP0020");
    module2.setName("Database Systems");
    moduleRepository.save(module2);

    List<Module> modules = (List<Module>) moduleRepository.findAll();
    assertEquals(2, modules.size());
  }
  
  @Test
  public void testFindByCourse() {

    Course course = new Course();
    course.setCourseName("Computer Sciences");
    entityManager.persist(course);

    Course course2 = new Course();
    course2.setCourseName("English");
    entityManager.persist(course2);

    Module module1 = new Module();
    module1.setCode("COMP0010");
    module1.setName("Software Engineering");
    module1.setCourseName(course);
    entityManager.persist(module1);

    Module module2 = new Module();
    module2.setCode("COMP0020");
    module2.setName("Database Systems");
    module2.setCourseName(course);
    entityManager.persist(module2);

    Module module3 = new Module();
    module3.setCode("ENG0010");
    module3.setName("English Literature");
    module3.setCourseName(course2);
    entityManager.persist(module3);

    List<Module> modules = moduleRepository.findByCourseName(course);

    assertNotNull(modules);
    assertEquals(2, modules.size());
    assertTrue(modules.stream().anyMatch(m -> m.getCode().equals("COMP0010")));
    assertTrue(modules.stream().anyMatch(m -> m.getCode().equals("COMP0020")));
    assertFalse(modules.stream().anyMatch(m -> m.getCode().equals("COMP0030")));
  }
  @Test
  public void testFindByProfessor() {

    Account professor1 = new Account();
    professor1.setFirstName("John");
    professor1.setLastName("Doe");
    professor1.setUserName("jdoe");
    professor1.setEmail("jdoe@example.com");
    professor1.setPassword("password123");
    professor1.setAccountType(AccountType.PROFESSOR);
    entityManager.persist(professor1);

    Account professor2 = new Account();
    professor2.setFirstName("Jane");
    professor2.setLastName("Smith");
    professor2.setUserName("jsmith");
    professor2.setEmail("jsmith@example.com");
    professor2.setPassword("password456");
    professor2.setAccountType(AccountType.PROFESSOR);
    entityManager.persist(professor2);

    Module module1 = new Module();
    module1.setCode("COMP0010");
    module1.setName("Software Engineering");
    module1.setModuleLead(professor1);
    entityManager.persist(module1);

    Module module2 = new Module();
    module2.setCode("COMP0020");
    module2.setName("Database Systems");
    module2.setModuleLead(professor1);
    entityManager.persist(module2);

    Module module3 = new Module();
    module3.setCode("ENG0010");
    module3.setName("English Literature");
    module3.setModuleLead(professor2);
    entityManager.persist(module3);

    List<Module> modulesByProfessor1 = moduleRepository.findByModuleLead(professor1);

    assertNotNull(modulesByProfessor1);
    assertEquals(2, modulesByProfessor1.size());
    assertTrue(modulesByProfessor1.stream().anyMatch(m -> m.getCode().equals("COMP0010")));
    assertTrue(modulesByProfessor1.stream().anyMatch(m -> m.getCode().equals("COMP0020")));
    assertFalse(modulesByProfessor1.stream().anyMatch(m -> m.getCode().equals("ENG0010")));
  }
}
