package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;

import java.util.List;

@DataJpaTest
public class CourseRepositoryTest {

  @Autowired
  private CourseRepository courseRepository;

  @Autowired
  private EntityManager entityManager;
  
  @AfterEach
  void tearDown() {
    courseRepository.deleteAll();
  }

  @BeforeEach
  void setUp() {
    courseRepository.deleteAll();
  }

  @Test
  public void testSaveCourse() {
    Course course = new Course();
    course.setCourseName("Computer Science");
    courseRepository.save(course);

    Course fetchedCourse = courseRepository.findById("Computer Science").orElse(null);
    assertNotNull(fetchedCourse);
    assertEquals("Computer Science", fetchedCourse.getCourseName());
  }

  @Test
  public void testDeleteCourse() {
    Course course = new Course();
    course.setCourseName("Computer Studies");
    courseRepository.save(course);

    courseRepository.deleteById("Computer Science");
    assertFalse(courseRepository.findById("Computer Science").isPresent());
  }

  @Test
  public void testFindAllCourses() {
    Course course1 = new Course();
    course1.setCourseName("Computer Engineering");
    entityManager.persist(course1);

    Course course2 = new Course();
    course2.setCourseName("Mathematics");
    entityManager.persist(course2);

    Course course3 = new Course();
    course3.setCourseName("Physics");
    entityManager.persist(course3);

    List<Course> courses = (List<Course>) courseRepository.findAll();

    assertNotNull(courses);
    assertEquals(3, courses.size());
    assertTrue(courses.stream().anyMatch(c -> c.getCourseName().equals("Computer Engineering")));
    assertTrue(courses.stream().anyMatch(c -> c.getCourseName().equals("Mathematics")));
    assertTrue(courses.stream().anyMatch(c -> c.getCourseName().equals("Physics")));
  }
}
