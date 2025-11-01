package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import jakarta.persistence.EntityManager;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;

@DataJpaTest
public class RegistrationRepositoryTest {

  @Autowired
  private RegistrationRepository registrationRepository;

  @Autowired
  private EntityManager entityManager;

  @AfterEach
  void tearDown() {
    registrationRepository.deleteAll();
  }

  @Test
  public void testSaveRegistration() {
    Account student = new Account();
    student.setUserName("testuser");
    student.setPassword("password123");
    student.setEmail("a@b.c");
    entityManager.persist(student);

    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    module.setMnc(false);
    entityManager.persist(module);

    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registrationRepository.save(registration);

    assertNotNull(registrationRepository.findById(registration.getId()));
  }

  @Test
  public void testDeleteRegistration() {
    Account student = new Account();
    student.setUserName("testuser");
    student.setPassword("password123");
    student.setEmail("a@b.c");
    entityManager.persist(student);

    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    module.setMnc(false);
    entityManager.persist(module);

    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registrationRepository.save(registration);

    registrationRepository.deleteById(registration.getId());

    assertFalse(registrationRepository.findById(registration.getId()).isPresent());
  }

  @Test
  public void testFindRegistrationsByStudent() {
    Account student = new Account();
    student.setUserName("testuser");
    student.setPassword("password123");
    student.setEmail("a@b.c");
    entityManager.persist(student);

    Module module1 = new Module();
    module1.setCode("COMP0010");
    module1.setName("Software Engineering");
    entityManager.persist(module1);

    Module module2 = new Module();
    module2.setCode("COMP0009");
    module2.setName("Logic");
    entityManager.persist(module2);

    Registration registration1 = new Registration();
    registration1.setStudent(student);
    registration1.setModule(module1);
    registrationRepository.save(registration1);

    Registration registration2 = new Registration();
    registration2.setStudent(student);
    registration2.setModule(module2);
    registrationRepository.save(registration2);

    List<Registration> registrations = registrationRepository.findByStudent(student);

    assertEquals(2, registrations.size());
  }

  @Test
  public void testFindRegistrationsByModule() {
    Account student1 = new Account();
    student1.setUserName("testuser1");
    student1.setPassword("password123");
    student1.setEmail("a@b.c");
    entityManager.persist(student1);

    Account student2 = new Account();
    student2.setUserName("testuser2");
    student2.setPassword("password123");
    student2.setEmail("a@b.cd");
    entityManager.persist(student2);

    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    entityManager.persist(module);

    Registration registration1 = new Registration();
    registration1.setStudent(student1);
    registration1.setModule(module);
    registrationRepository.save(registration1);

    Registration registration2 = new Registration();
    registration2.setStudent(student2);
    registration2.setModule(module);
    registrationRepository.save(registration2);

    List<Registration> registrations = registrationRepository.findByModule(module);

    assertEquals(2, registrations.size());
  }

  @Test
  public void testFindByStudentAndModule() {
    Account student = new Account();
    student.setUserName("testuser");
    student.setPassword("password123");
    student.setEmail("a@b.c");
    entityManager.persist(student);

    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    entityManager.persist(module);

    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registrationRepository.save(registration);

    Registration foundRegistration = registrationRepository.findByStudentAndModule(student, module);

    assertNotNull(foundRegistration, "Registration should not be null");
    assertEquals(student.getId(), foundRegistration.getStudent().getId(),
        "Student ID should match");
    assertEquals(module.getCode(), foundRegistration.getModule().getCode(),
        "Module code should match");
  }

}
