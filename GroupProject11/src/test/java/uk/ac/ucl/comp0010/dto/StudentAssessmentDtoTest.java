package uk.ac.ucl.comp0010.dto;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;

public class StudentAssessmentDtoTest {

  @Test
  void testConstructor() {
    Assessment assessment = new Assessment();
    assessment.setId(1L);
    Registration registration = new Registration();
    registration.setId(1L);
    Account account = new Account();
    account.setId(1L);
    registration.setStudent(account);
    StudentAssessment sa = new StudentAssessment();
    sa.setAssessment(assessment);
    sa.setRegistration(registration);
    StudentAssessmentDto studentAssessmentDto = new StudentAssessmentDto(sa);
    assert studentAssessmentDto.getAssessmentId().equals(1L);
  }

  @Test
  void testConstructorNull() {
    Assessment assessment = new Assessment();
    Registration registration = new Registration();
    Account account = new Account();
    registration.setStudent(account);
    StudentAssessment sa = new StudentAssessment();
    sa.setAssessment(assessment);
    sa.setRegistration(registration);
    StudentAssessmentDto studentAssessmentDto = new StudentAssessmentDto(sa);
    assertNull(studentAssessmentDto.getAssessmentId());
  }

  @Test
  void testConstructorNullInput() {
    StudentAssessment sa = new StudentAssessment();
    StudentAssessmentDto studentAssessmentDto = new StudentAssessmentDto(sa);
    assertNull(studentAssessmentDto.getAssessmentId());
  }
}
