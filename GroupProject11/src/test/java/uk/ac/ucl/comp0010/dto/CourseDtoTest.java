package uk.ac.ucl.comp0010.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;

public class CourseDtoTest {

  @Test
  void testGettersAndSetters() {
    CourseDto courseDto = new CourseDto();
    courseDto.setCourseName("Computer Science");
    List<String> modules = Arrays.asList("Module1", "Module2");
    courseDto.setModules(modules);

    assertEquals("Computer Science", courseDto.getCourseName());
    assertEquals(modules, courseDto.getModules());
  }

  @Test
  void testDefaultConstructor() {
    CourseDto courseDto = new CourseDto();
    assertNull(courseDto.getCourseName());
    assertNull(courseDto.getModules());
  }

  @Test
  void testConstructor() {
    Course course = new Course();
    course.setCourseName("Computer Science");
    Module module1 = new Module();
    module1.setName("Module1");
    module1.setCode("M1");
    course.setModules(List.of(module1));
    CourseDto courseDto = new CourseDto(course);
    assertEquals(courseDto.getCourseName(), course.getCourseName());
  }
}