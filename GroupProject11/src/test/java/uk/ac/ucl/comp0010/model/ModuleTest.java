package uk.ac.ucl.comp0010.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.model.Course;


/**
 * Unit tests for the Module class.
 */
public class ModuleTest {

  @Test
  public void testGettersAndSetters() {
    Module module = new Module();

    // Set values for code, name, and mnc
    module.setCode("COMP0010");
    module.setName("Software Engineering");
    module.setMnc(Boolean.FALSE);

    // Verify getters
    assertEquals("COMP0010", module.getCode());
    assertEquals("Software Engineering", module.getName());
    assertEquals(Boolean.FALSE, module.getMnc());
  }

  @Test
  public void testManyToOneRelationshipWithCourse() {
    // Create a Course instance
    Course course = new Course();
    course.setCourseName("Computer Science");

    // Create a Module instance and associate it with the course
    Module module = new Module();
    module.setCode("CS101");
    module.setName("Introduction to Computer Science");
    module.setCourseName(course);

    // Verify the relationship
    assertEquals(course, module.getCourseName());
    assertEquals("Computer Science", module.getCourseName().getCourseName());
  }

  @Test
  public void testOneToManyRelationshipWithAssessments() {
    // Create a Module instance
    Module module = new Module();
    module.setCode("CS101");

    // Create a list of Assessments
    List<Assessment> assessments = new ArrayList<>();

    Assessment assessment1 = new Assessment();
    assessment1.setId(1L);
    assessment1.setWeight(0.4);
    assessment1.setFeedback("Good progress");
    assessment1.setModule(module);

    Assessment assessment2 = new Assessment();
    assessment2.setId(2L);
    assessment2.setWeight(0.6);
    assessment2.setFeedback("Final exam");
    assessment2.setModule(module);

    assessments.add(assessment1);
    assessments.add(assessment2);

    assertEquals(2, assessments.size());
    assertEquals(assessment1, assessments.get(0));
    assertEquals(assessment2, assessments.get(1));

    assertEquals(module, assessment1.getModule());
    assertEquals(module, assessment2.getModule());
  }

  @Test
  public void testInvalidModuleCode() {
    Module module = new Module();

    IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> {
      module.setCode("");
    });
    assertEquals("Module code cannot be empty.", exception1.getMessage());

    IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class, () -> {
      module.setCode(null);
    });
    assertEquals("Module code cannot be empty.", exception2.getMessage());
  }

  @Test
  void testSetAndGetRegistrations() {

    Module module = new Module();

    List<Registration> registrations = new ArrayList<>();
    Registration registration1 = new Registration();
    registration1.setId(1L);

    Registration registration2 = new Registration();
    registration2.setId(2L);

    registrations.add(registration1);
    registrations.add(registration2);

    module.setRegistrations(registrations);

    List<Registration> retrievedRegistrations = module.getRegistrations();

    // Verify the list was set and retrieved correctly
    assertNotNull(retrievedRegistrations, "Registrations list should not be null");
    assertEquals(2, retrievedRegistrations.size(), "Registrations list size should match");
    assertEquals(1L, retrievedRegistrations.get(0).getId(), "First registration ID should match");
    assertEquals(2L, retrievedRegistrations.get(1).getId(), "Second registration ID should match");
  }

  @Test
  void testGetAssessments() {

    Module module = new Module();

    List<Assessment> assessments = new ArrayList<>();

    Assessment assessment1 = new Assessment();
    assessment1.setId(1L);
    assessment1.setWeight(40.0);
    assessment1.setFeedback("Course Work");

    Assessment assessment2 = new Assessment();
    assessment2.setId(2L);
    assessment2.setWeight(60.0);
    assessment2.setFeedback("Final exam");

    assessments.add(assessment1);
    assessments.add(assessment2);

    module.setAssessments(assessments);

    List<Assessment> retrievedAssessments = module.getAssessments();

    assertNotNull(retrievedAssessments, "Assessments list should not be null");
    assertEquals(2, retrievedAssessments.size(), "Assessments list size should match");
    assertEquals(1L, retrievedAssessments.get(0).getId(), "First assessment ID should match");
    assertEquals(2L, retrievedAssessments.get(1).getId(), "Second assessment ID should match");
  }

  @Test
  void testSetAssessments_ValidAssessments_Success() {

    Module module = new Module();

    List<Assessment> assessments = new ArrayList<>();
    Assessment assessment1 = new Assessment();
    assessment1.setWeight(60.0);

    Assessment assessment2 = new Assessment();
    assessment2.setWeight(40.0);

    assessments.add(assessment1);
    assessments.add(assessment2);

    module.setAssessments(assessments);

    assertNotNull(module.getAssessments(), "Assessments list should not be null");
    assertEquals(2, module.getAssessments().size(), "Assessments list size should match");
  }

  @Test
  void testSetAssessments_InvalidTotalWeight_ThrowsException() {
    // Create a Module instance
    Module module = new Module();

    List<Assessment> assessments = new ArrayList<>();
    Assessment assessment1 = new Assessment();
    assessment1.setWeight(70.0);

    Assessment assessment2 = new Assessment();
    assessment2.setWeight(20.0);

    assessments.add(assessment1);
    assessments.add(assessment2);

    Exception exception = assertThrows(IllegalArgumentException.class, () ->
        module.setAssessments(assessments));

    assertEquals("Total weight of assessments must equal 100.", exception.getMessage());
  }

  @Test
  void testSetAssessments_Null_Success() {

    Module module = new Module();

    module.setAssessments(null);

    assertNotNull(module.getAssessments(), "Assessments list should not be null");
    assertTrue(module.getAssessments().isEmpty(), "Assessments list should be empty");
  }
}
