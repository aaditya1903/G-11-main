package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;

@DataJpaTest
public class StudentAssessmentRepositoryTest {

  @Autowired
  private StudentAssessmentRepository studentAssessmentRepository;

  @Autowired
  private EntityManager entityManager;
  @Autowired
  private RegistrationRepository registrationRepository;
  @Autowired
  private AssessmentRepository assessmentRepository;

  @AfterEach
  void tearDown() {
    studentAssessmentRepository.deleteAll();
  }

  @Test
  public void testSaveStudentAssessment() {
    StudentAssessment studentAssessment = new StudentAssessment();

    studentAssessmentRepository.save(studentAssessment);

    assertNotNull(studentAssessmentRepository.findById(studentAssessment.getId()));
  }

  @Test
  public void testDeleteStudentAssessment() {
    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessmentRepository.save(studentAssessment);
    Long studentAssessmentId = studentAssessment.getId();
    studentAssessmentRepository.deleteById(studentAssessmentId);

    assertFalse(studentAssessmentRepository.findById(studentAssessment.getId()).isPresent());
  }

  @Test
  public void testGetAllAssessmentsForStudentAndAssessment() {
    Registration registration = new Registration();
    Assessment assessment = new Assessment();
    assessment.setName("Test Assessment");
    StudentAssessment studentAssessment = new StudentAssessment();
    registrationRepository.save(registration);
    assessmentRepository.save(assessment);

    studentAssessment.setRegistration(registration);
    studentAssessment.setAssessment(assessment);
    studentAssessmentRepository.save(studentAssessment);
    List<StudentAssessment> studentAssessments = studentAssessmentRepository.findAllByRegistrationAndAssessment(
        registration, assessment);

    assertEquals(1, studentAssessments.size());
  }

  @Test
  public void testFindStudentAssessmentsByRegistration() {
    Account student = new Account();
    student.setFirstName("Jane");
    student.setLastName("Doe");
    student.setUserName("jdoe");
    student.setEmail("jdoe@example.com");
    student.setPassword("password123");
    student.setAccountType(AccountType.STUDENT);
    entityManager.persist(student);

    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    entityManager.persist(module);

    Module module2 = new Module();
    module2.setCode("COMP0020");
    module2.setName("Database Systems");
    entityManager.persist(module2);

    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    entityManager.persist(registration);

    Registration registration2 = new Registration();
    registration2.setStudent(student);
    registration2.setModule(module2);
    entityManager.persist(registration2);

    Assessment assessment1 = new Assessment();
    assessment1.setFeedback("Feedback 1");
    assessment1.setName("Test Assessment");
    entityManager.persist(assessment1);

    Assessment assessment2 = new Assessment();
    assessment2.setFeedback("Feedback 2");
    assessment2.setName("Test Assessment");
    entityManager.persist(assessment2);

    Assessment assessment3 = new Assessment();
    assessment3.setFeedback("Feedback 3");
    assessment3.setName("Test Assessment");
    entityManager.persist(assessment3);

    StudentAssessment studentAssessment1 = new StudentAssessment();
    studentAssessment1.setRegistration(registration);
    studentAssessment1.setAssessment(assessment1);
    entityManager.persist(studentAssessment1);

    StudentAssessment studentAssessment2 = new StudentAssessment();
    studentAssessment2.setRegistration(registration);
    studentAssessment2.setAssessment(assessment2);
    entityManager.persist(studentAssessment2);

    StudentAssessment studentAssessment3 = new StudentAssessment();
    studentAssessment3.setRegistration(registration2);
    studentAssessment3.setAssessment(assessment3);
    entityManager.persist(studentAssessment3);

    List<StudentAssessment> studentAssessments = studentAssessmentRepository.findAllByRegistration(registration);

    assertNotNull(studentAssessments);
    assertEquals(2, studentAssessments.size());
    assertTrue(studentAssessments.stream().anyMatch(sa -> sa.getAssessment().getFeedback().equals("Feedback 1")));
    assertTrue(studentAssessments.stream().anyMatch(sa -> sa.getAssessment().getFeedback().equals("Feedback 2")));
  }
  @Test
  public void testFindStudentAssessmentsByAssessment() {

    Account student = new Account();
    student.setFirstName("John");
    student.setLastName("Doe");
    student.setUserName("jdoe");
    student.setEmail("jdoe@example.com");
    student.setPassword("password123");
    student.setAccountType(AccountType.STUDENT);
    entityManager.persist(student);

    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    entityManager.persist(module);

    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    entityManager.persist(registration);

    Assessment assessment1 = new Assessment();
    assessment1.setFeedback("Feedback 1");
    assessment1.setName("Test Assessment");
    entityManager.persist(assessment1);

    Assessment assessment2 = new Assessment();
    assessment2.setFeedback("Feedback 2");
    assessment2.setName("Test Assessment");
    entityManager.persist(assessment2);

    StudentAssessment studentAssessment1 = new StudentAssessment();
    studentAssessment1.setRegistration(registration);
    studentAssessment1.setAssessment(assessment1);
    entityManager.persist(studentAssessment1);

    StudentAssessment studentAssessment2 = new StudentAssessment();
    studentAssessment2.setRegistration(registration);
    studentAssessment2.setAssessment(assessment2);
    entityManager.persist(studentAssessment2);

    List<StudentAssessment> studentAssessmentsForAssessment1 = studentAssessmentRepository.findAllByAssessment(assessment1);

    assertNotNull(studentAssessmentsForAssessment1);
    assertEquals(1, studentAssessmentsForAssessment1.size());
    assertTrue(studentAssessmentsForAssessment1.stream().anyMatch(sa -> sa.getAssessment().getFeedback().equals("Feedback 1")));
  }
}
