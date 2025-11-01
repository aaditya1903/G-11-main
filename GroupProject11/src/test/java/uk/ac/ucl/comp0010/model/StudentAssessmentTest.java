package uk.ac.ucl.comp0010.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;

public class StudentAssessmentTest {

  @Test
  public void testGettersAndSetters() {
    StudentAssessment studentAssessment = new StudentAssessment();

    // Set values
    studentAssessment.setId(1L);
    studentAssessment.setScore(80.0F);
    studentAssessment.setIndividualFeedback("Good job!");

    // Assert values
    assertEquals(1L, studentAssessment.getId());
    assertEquals(80.0F, studentAssessment.getScore());
    assertEquals("Good job!", studentAssessment.getIndividualFeedback());
  }

  @Test
  public void testRelationshipWithRegistration() {
    // Create a Registration instance
    Registration registration = new Registration();
    registration.setId(100L);

    // Create a StudentAssessment instance and associate it with the Registration
    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setId(1L);
    studentAssessment.setRegistration(registration);

    // Verify the relationship
    assertEquals(registration, studentAssessment.getRegistration());
    assertEquals(100L, studentAssessment.getRegistration().getId());
  }

  @Test
  public void testRelationshipWithAssessment() {
    Assessment assessment = new Assessment();
    assessment.setId(200L);
    assessment.setWeight(0.6);
    assessment.setFeedback("Final Exam");

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setId(1L);
    studentAssessment.setAssessment(assessment);

    assertEquals(assessment, studentAssessment.getAssessment());
    assertEquals(200L, studentAssessment.getAssessment().getId());
    assertEquals(0.6, studentAssessment.getAssessment().getWeight());
  }

  @Test
  public void testScoreTooLow() {
    StudentAssessment studentAssessment = new StudentAssessment();

    InvalidDataException exception = assertThrows(InvalidDataException.class, () -> {
      studentAssessment.setScore(-10.0F);
    });
  }

  @Test
  public void testScoreTooHigh() {
    StudentAssessment studentAssessment = new StudentAssessment();

    InvalidDataException exception = assertThrows(InvalidDataException.class, () -> {
      studentAssessment.setScore(110.0F);
    });
  }

  @Test
  public void testNullScore() {
    StudentAssessment studentAssessment = new StudentAssessment();

    InvalidDataException exception = assertThrows(InvalidDataException.class, () -> {
      studentAssessment.setScore(null);
    });
  }

  @Test
  public void testEmptyFeedback() {
    // Create a StudentAssessment instance
    StudentAssessment studentAssessment = new StudentAssessment();
    IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> {
      studentAssessment.setIndividualFeedback("");
    });
    assertEquals("Feedback cannot be empty.", exception1.getMessage());

    IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class, () -> {
      studentAssessment.setIndividualFeedback(null);
    });
    assertEquals("Feedback cannot be empty.", exception2.getMessage());
  }
}
