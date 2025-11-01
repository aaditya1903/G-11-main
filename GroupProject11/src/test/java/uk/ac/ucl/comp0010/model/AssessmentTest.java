package uk.ac.ucl.comp0010.model;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.exception.InvalidDataException;

/**
 * Unit tests for the Assessment class.
 */

public class AssessmentTest {
  @Test
  public void testGettersAndSetters() {
    Assessment assessment = new Assessment();

    // Set values
    assessment.setId(1L);
    assessment.setWeight(0.4);
    assessment.setFeedback("Excellent work!");

    // Assert values
    assertEquals(1L, assessment.getId());
    assertEquals(0.4, assessment.getWeight());
    assertEquals("Excellent work!", assessment.getFeedback());
  }

  @Test
  public void testWeightTooLow() {
    Assessment assessment = new Assessment();

    // Invalid weight: negative value
    InvalidDataException exception = assertThrows(InvalidDataException.class, () -> {
      assessment.setWeight(-0.5);
    });
  }

  @Test
  public void testWeightTooHigh() {
    Assessment assessment = new Assessment();

    // Invalid weight: above 100
    InvalidDataException exception = assertThrows(InvalidDataException.class, () -> {
      assessment.setWeight(101.0);
    });
  }

  @Test
  public void testWeightNull() {
    Assessment assessment = new Assessment();

    // Invalid weight: null
    InvalidDataException exception = assertThrows(InvalidDataException.class, () -> {
      assessment.setWeight(null);
    });
  }

  @Test
  void testSetFeedback_ValidFeedback_Success() {
    Assessment assessment = new Assessment();

    String validFeedback = "This is valid feedback with a reasonable length.";
    assessment.setFeedback(validFeedback);

    assertEquals(validFeedback, assessment.getFeedback());
  }

  @Test
  void testSetFeedback_NullFeedback_Success() {

    Assessment assessment = new Assessment();

    assessment.setFeedback(null);

    assertNull(assessment.getFeedback());
  }

  @Test
  void testSetFeedback_TooLongFeedback_ThrowsException() {

    Assessment assessment = new Assessment();

    String longFeedback = "A".repeat(1251); // Generate feedback of 1251 characters

    Exception exception = assertThrows(InvalidDataException.class, () ->
        assessment.setFeedback(longFeedback));

    assertEquals("Feedback cannot exceed 1250 characters.", exception.getMessage());
  }

  @Test
  public void testRelationshipWithModule() {
    Module module = new Module();
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    Assessment assessment = new Assessment();
    assessment.setId(1L);
    assessment.setModule(module);
    assertEquals(module, assessment.getModule());
    assertEquals("COMP0010", assessment.getModule().getCode());
    assertEquals("Software Engineering", assessment.getModule().getName());
  }

  @Test
  public void testModuleLinking() {
    Module module = new Module();
    module.setCode("MATH0010");
    module.setName("Advanced Calculus");

    Assessment assessment = new Assessment();
    assessment.setId(2L);
    assessment.setFeedback("Final Exam");
    assessment.setModule(module);

    assertNotNull(assessment.getModule());
    assertEquals("MATH0010", assessment.getModule().getCode());
    assertEquals("Advanced Calculus", assessment.getModule().getName());
  }


  @Test
  void testSetAndGetStudentAssessments_Success() {

    Assessment assessment = new Assessment();

    List<StudentAssessment> studentAssessments = new ArrayList<>();
    StudentAssessment studentAssessment1 = new StudentAssessment();
    studentAssessment1.setId(1L);
    studentAssessment1.setScore(85.0F);

    StudentAssessment studentAssessment2 = new StudentAssessment();
    studentAssessment2.setId(2L);
    studentAssessment2.setScore(90.0F);

    studentAssessments.add(studentAssessment1);
    studentAssessments.add(studentAssessment2);

    assessment.setStudentAssessments(studentAssessments);

    List<StudentAssessment> retrievedAssessments = assessment.getStudentAssessments();

    assertNotNull(retrievedAssessments);
    assertEquals(2, retrievedAssessments.size());
    assertEquals(1L, retrievedAssessments.get(0).getId());
    assertEquals(2L, retrievedAssessments.get(1).getId());
    assertEquals(85.0F, retrievedAssessments.get(0).getScore());
    assertEquals(90.0F, retrievedAssessments.get(1).getScore());
  }
}
