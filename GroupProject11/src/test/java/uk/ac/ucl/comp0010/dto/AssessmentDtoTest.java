package uk.ac.ucl.comp0010.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;

public class AssessmentDtoTest {

  @Test
  void testGettersAndSetters() {
    AssessmentDto assessmentDto = new AssessmentDto();
    assessmentDto.setId(1L);
    assessmentDto.setName("Midterm Exam");
    assessmentDto.setWeight(50.0);
    assessmentDto.setFeedback("Good job");
    assessmentDto.setModuleCode("CS101");

    assertEquals(1L, assessmentDto.getId());
    assertEquals("Midterm Exam", assessmentDto.getName());
    assertEquals(50.0, assessmentDto.getWeight());
    assertEquals("Good job", assessmentDto.getFeedback());
    assertEquals("CS101", assessmentDto.getModuleCode());
  }

  @Test
  void testDefaultConstructor() {
    AssessmentDto assessmentDto = new AssessmentDto();
    assertNull(assessmentDto.getId());
    assertNull(assessmentDto.getName());
    assertNull(assessmentDto.getWeight());
    assertNull(assessmentDto.getFeedback());
    assertNull(assessmentDto.getModuleCode());
  }

  @Test
  void testConstructor() {
    Assessment assessment = new Assessment();
    assessment.setId(1L);
    assessment.setName("Midterm Exam");
    assessment.setWeight(50.0);
    assessment.setFeedback("Good job");
    Module module = new Module();
    module.setCode("CS101");
    assessment.setModule(module);

    AssessmentDto assessmentDto = new AssessmentDto(assessment);

    assertEquals(1L, assessmentDto.getId());
    assertEquals("Midterm Exam", assessmentDto.getName());
    assertEquals(50.0, assessmentDto.getWeight());
    assertEquals("Good job", assessmentDto.getFeedback());
    assertEquals("CS101", assessmentDto.getModuleCode());
  }
}