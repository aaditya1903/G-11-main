package uk.ac.ucl.comp0010.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.CourseRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CourseServiceTest {

  @Mock
  private CourseRepository courseRepository;

  @Mock
  private AccountRepository accountRepository;

  @InjectMocks
  private CourseService courseService;

  private Account adminAccount;
  private Account studentAccount;
  private Course course;

  @BeforeEach
  void setUp() {
    // Initialize accounts
    adminAccount = new Account();
    adminAccount.setId(1L);
    adminAccount.setAccountType(AccountType.ADMIN);

    studentAccount = new Account();
    studentAccount.setId(2L);
    studentAccount.setAccountType(AccountType.STUDENT);

    // Initialize a course
    course = new Course();
    course.setCourseName("TestCourse");
  }

  @Test
  void testCreateCourse_AsAdmin_Success() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    when(courseRepository.findById("TestCourse")).thenReturn(Optional.empty());

    when(courseRepository.save(course)).thenReturn(course);

    Course createdCourse = courseService.createCourse(course, 1L);

    assertEquals(course, createdCourse);
    verify(courseRepository, times(1)).save(course);
  }

  @Test
  void testCreateCourse_AsNonAdmin_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        courseService.createCourse(course, 2L));

    assertEquals("Only admins can create courses.", exception.getMessage());
    verify(courseRepository, never()).save(any(Course.class));
  }

  @Test
  void testCreateCourse_EmptyAdminId_ThrowsException() {

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        courseService.createCourse(course, null));

    assertEquals("Only admins can create courses.", exception.getMessage());
    verify(courseRepository, never()).save(any(Course.class));
  }

  @Test
  void testCreateCourse_ExistingCourse_ThrowsException() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    when(courseRepository.findById("TestCourse")).thenReturn(Optional.of(course));

    Exception exception = assertThrows(InvalidDataException.class, () ->
        courseService.createCourse(course, 1L));

    assertEquals("Course already exists.", exception.getMessage());
    verify(courseRepository, never()).save(any(Course.class));
  }

  @Test
  void testCreateCourse_NullCourseName_ThrowsException() {

    course.setCourseName(null);

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    Exception exception = assertThrows(InvalidDataException.class, () ->
        courseService.createCourse(course, 1L));

    assertEquals("Course name is required to create a course.", exception.getMessage());
    verify(courseRepository, never()).save(any(Course.class));
  }

  @Test
  void testCreateCourse_EmptyCourseName_ThrowsException() {

    course.setCourseName("");

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    Exception exception = assertThrows(InvalidDataException.class, () ->
        courseService.createCourse(course, 1L));

    assertEquals("Course name is required to create a course.", exception.getMessage());
    verify(courseRepository, never()).save(any(Course.class));
  }

  @Test
  void testDeleteCourse_AsAdmin_Success() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    when(courseRepository.findById("TestCourse")).thenReturn(Optional.of(course));

    courseService.deleteCourse(course, 1L);

    verify(courseRepository, times(1)).delete(course);
  }

  @Test
  void testDeleteCourse_AsNonAdmin_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        courseService.deleteCourse(course, 2L));

    assertEquals("Only admins can delete courses.", exception.getMessage());
    verify(courseRepository, never()).delete(any(Course.class));
  }

  @Test
  void testDeleteCourse_EmptyAdminId_ThrowsException() {

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        courseService.deleteCourse(course, null));

    assertEquals("Only admins can delete courses.", exception.getMessage());
    verify(courseRepository, never()).delete(any(Course.class));
  }

  @Test
  void testDeleteCourse_NonexistentCourse_ThrowsException() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    when(courseRepository.findById("TestCourse")).thenReturn(Optional.empty());

    Exception exception = assertThrows(InvalidDataException.class, () ->
        courseService.deleteCourse(course, 1L));

    assertEquals("Course not found.", exception.getMessage());
    verify(courseRepository, never()).delete(any(Course.class));
  }

  @Test
  void testGetAllCourses_AsAdmin_Success() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    when(courseRepository.findAll()).thenReturn(null);

    courseService.getAllCourses(1L);

    verify(courseRepository, times(1)).findAll();
  }

  @Test
  void testGetAllCourses_AsNonAdmin_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        courseService.getAllCourses(2L));

    assertEquals("Only admins can view all courses.", exception.getMessage());
    verify(courseRepository, never()).findAll();
  }

  @Test
  void testGetAllCourses_EmptyAdminId_ThrowsException() {

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        courseService.getAllCourses(null));

    assertEquals("Only admins can view all courses.", exception.getMessage());
    verify(courseRepository, never()).findAll();
  }
}
