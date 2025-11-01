package uk.ac.ucl.comp0010.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Account;

public class ModuleDtoTest {

  @Test
  void testGettersAndSetters() {
    ModuleDto moduleDto = new ModuleDto();
    moduleDto.setCode("CS101");
    moduleDto.setName("Introduction to Computer Science");
    moduleDto.setModuleNonCondonable(true);
    moduleDto.setCourseName("Computer Science");
    moduleDto.setModuleLeadId(1L);
    List<AssessmentDto> assessments = List.of(new AssessmentDto());
    moduleDto.setAssessments(assessments);

    assertEquals("CS101", moduleDto.getCode());
    assertEquals("Introduction to Computer Science", moduleDto.getName());
    assertEquals(true, moduleDto.getModuleNonCondonable());
    assertEquals("Computer Science", moduleDto.getCourseName());
    assertEquals(1L, moduleDto.getModuleLeadId());
    assertEquals(assessments, moduleDto.getAssessments());
  }

  @Test
  void testDefaultConstructor() {
    ModuleDto moduleDto = new ModuleDto();
    assertNull(moduleDto.getCode());
    assertNull(moduleDto.getName());
    assertNull(moduleDto.getModuleNonCondonable());
    assertNull(moduleDto.getCourseName());
    assertNull(moduleDto.getModuleLeadId());
    assertNull(moduleDto.getAssessments());
  }

  @Test
  void testConstructor() {
    Module module = new Module();
    module.setCode("CS101");
    module.setName("Introduction to Computer Science");
    module.setMnc(true);
    Course course = new Course();
    course.setCourseName("Computer Science");
    module.setCourseName(course);
    Account moduleLead = new Account();
    moduleLead.setId(1L);
    module.setModuleLead(moduleLead);
    Assessment assessment = new Assessment();
    assessment.setId(1L);
    assessment.setWeight(100.0);
    module.setAssessments(List.of(assessment));

    ModuleDto moduleDto = new ModuleDto(module);

    assertEquals("CS101", moduleDto.getCode());
    assertEquals("Introduction to Computer Science", moduleDto.getName());
    assertEquals(true, moduleDto.getModuleNonCondonable());
    assertEquals("Computer Science", moduleDto.getCourseName());
    assertEquals(1L, moduleDto.getModuleLeadId());
    assertEquals(1L, moduleDto.getAssessments().get(0).getId());
  }
}