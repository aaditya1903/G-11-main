package uk.ac.ucl.comp0010.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.CourseRepository;

/**
 * A service manages Course.
 */
@Service
public class CourseService {

  @Autowired
  private CourseRepository courseRepository;

  @Autowired
  private AccountRepository accountRepository;

  /**
   * Create a course.
   *
   * @param course the course to be created
   * @return the created course
   */
  public Course createCourse(Course course, Long adminId) {
    // Authenticate admin
    if (course.getCourseName() == null || course.getCourseName().isEmpty()) {
      throw new InvalidDataException("Course name is required to create a course.");
    }
    Optional<Account> admin = accountRepository.findById(adminId);
    if (admin.isEmpty() || admin.get().getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins can create courses.");
    }

    // Check if the course already exists
    if (courseRepository.findById(course.getCourseName()).isPresent()) {
      throw new InvalidDataException("Course already exists.");
    }

    // Save the course
    return courseRepository.save(course);
  }

  /**
   * Delete a course.
   *
   * @param course the course to be deleted
   */
  public void deleteCourse(Course course, Long adminId) {
    // Authenticate admin
    Optional<Account> admin = accountRepository.findById(adminId);
    if (admin.isEmpty() || admin.get().getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins can delete courses.");
    }

    // Verify the course exists
    Optional<Course> existingCourse = courseRepository.findById(course.getCourseName());
    if (existingCourse.isEmpty()) {
      throw new InvalidDataException("Course not found.");
    }

    // Delete the course
    courseRepository.delete(existingCourse.get());
  }

  /**
   * Get all courses.
   *
   * @param adminId the id of the admin
   * @return list of all courses
   */
  public List<Course> getAllCourses(Long adminId) {
    Optional<Account> admin = accountRepository.findById(adminId);
    if (admin.isEmpty() || admin.get().getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins can view all courses.");
    }
    return (List<Course>) courseRepository.findAll();
  }
}

