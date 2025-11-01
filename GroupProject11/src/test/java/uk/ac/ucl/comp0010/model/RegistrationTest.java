package uk.ac.ucl.comp0010.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.enums.AccountType;

/**
 * Unit tests for the Registration class.
 */
public class RegistrationTest {
  @Test
  public void testGettersAndSetters() {
    Registration registration = new Registration();

    // Set values
    registration.setId(1L);

    // Assert values
    assertEquals(1L, registration.getId());
  }

  @Test
  public void testStudentRelationship() {
    Registration registration = new Registration();
    // Create and set a student
    Account student = new Account();
    student.setId(100L);
    student.setAccountType(AccountType.STUDENT);
    registration.setStudent(student);

    // Create and set a module
    Module module = new Module();
    module.setCode("COMP0010");
    registration.setModule(module);

    // Verify relationships
    assertEquals(student, registration.getStudent());
    assertEquals(100L, registration.getStudent().getId());
    assertEquals(module, registration.getModule());
    assertEquals("COMP0010", registration.getModule().getCode());
  }

  @Test
  public void testOneToManyRelationshipWithStudentAssessment() {
    // Create a Registration instance
    Registration registration = new Registration();
    registration.setId(1L);

    // Create a list of StudentAssessment
    List<StudentAssessment> assessments = new ArrayList<>();

    StudentAssessment assessment1 = new StudentAssessment();
    assessment1.setId(1L);
    assessment1.setScore(85F);
    assessment1.setRegistration(registration);

    StudentAssessment assessment2 = new StudentAssessment();
    assessment2.setId(2L);
    assessment2.setScore(90F);
    assessment2.setRegistration(registration);

    // Add assessments to the list
    assessments.add(assessment1);
    assessments.add(assessment2);

    // Verify the one-to-many relationship
    assertEquals(2, assessments.size());
    assertEquals(assessment1, assessments.get(0));
    assertEquals(assessment2, assessments.get(1));

    assertEquals(registration, assessment1.getRegistration());
    assertEquals(registration, assessment2.getRegistration());
  }

  @Test
  public void testGetStudentAssessments() {
    Registration registration = new Registration();
    List<StudentAssessment> studentAssessments = new ArrayList<>();
    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setId(1L);
    studentAssessment.setScore(85F);
    studentAssessment.setRegistration(registration);
    studentAssessments.add(studentAssessment);
    registration.setStudentAssessments(studentAssessments);
    assertEquals(studentAssessments, registration.getStudentAssessments());
  }
}
