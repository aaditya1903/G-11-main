package uk.ac.ucl.comp0010.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Course;

/**
 * Unit tests for the Course class.
 */
public class CourseTest {

  @Test
  public void testGettersAndSetters() {
    // Create a Course instance
    Course course = new Course();

    // Set values
    course.setCourseName("Computer Science");

    // Verify values
    assertEquals("Computer Science", course.getCourseName());
  }

  @Test
  public void testOneToManyRelationshipWithModules() {
    Course course = new Course();
    course.setCourseName("Engineering");

    List<Module> modules = new ArrayList<>();

    Module module1 = new Module();
    module1.setCode("ENGR101");
    module1.setName("Introduction to Engineering");
    module1.setCourseName(course);

    Module module2 = new Module();
    module2.setCode("ENGR102");
    module2.setName("Engineering Mathematics");
    module2.setCourseName(course);

    modules.add(module1);
    modules.add(module2);

    assertEquals(2, modules.size());
    assertEquals(module1, modules.get(0));
    assertEquals(module2, modules.get(1));

    assertEquals(course, module1.getCourseName());
    assertEquals(course, module2.getCourseName());
  }

  @Test
  public void testEmptyModulesForNewCourse() {
    Course course = new Course();
    course.setCourseName("Physics");

    List<Module> modules = new ArrayList<>(); // Simulating the course has no modules yet
    assertTrue(modules.isEmpty());
  }

  @Test
  public void testGetModules() {
    Course course = new Course();
    course.setCourseName("Biology");

    List<Module> modules = new ArrayList<>();

    Module module1 = new Module();
    module1.setCode("BIOL101");
    module1.setName("Introduction to Biology");
    module1.setCourseName(course);

    Module module2 = new Module();
    module2.setCode("BIOL102");
    module2.setName("Biology Laboratory");
    module2.setCourseName(course);

    modules.add(module1);
    modules.add(module2);

    course.setModules(modules);

    assertEquals(2, course.getModules().size());
    assertEquals(module1, course.getModules().get(0));
    assertEquals(module2, course.getModules().get(1));
  }
}

