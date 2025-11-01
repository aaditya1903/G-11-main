package uk.ac.ucl.comp0010.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.CourseDto;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.service.CourseService;

/**
 * CourseController to handle course-related requests.
 */
@RestController
@RequestMapping("/course")
public class CourseController {

  private final CourseService courseService;

  /**
   * Constructor for the CourseController.
   *
   * @param courseService the course service
   */
  public CourseController(CourseService courseService) {
    this.courseService = courseService;
  }

  /**
   * Add a course.
   *
   * @param courseDto the course Dto
   * @param adminId the ID of the admin adding a course
   * @return the new course
   */
  @PostMapping("/add")
  public ResponseEntity<CourseDto> addCourse(@RequestBody CourseDto courseDto,
      @RequestParam Long adminId) {
    System.out.println("Course name: " + courseDto.getCourseName());
    Course course = new Course();
    course.setCourseName(courseDto.getCourseName());

    course = courseService.createCourse(course, adminId); // Pass the entity to the service
    return ResponseEntity.ok(new CourseDto(course));
  }

  /**
   * Update a course.
   *
   * @param courseDto the course Dto
   * @param adminId the ID of the admin updating a course
   * @return the updated course
   */
  @PutMapping("/update")
  public ResponseEntity<CourseDto> updateCourse(@RequestBody CourseDto courseDto,
      @RequestParam Long adminId) {
    Course course = new Course();
    course.setCourseName(courseDto.getCourseName());

    course = courseService.createCourse(course, adminId); // Reuse the same service method
    return ResponseEntity.ok(new CourseDto(course)); // Convert entity back to Dto
  }

  /**
   * Delete a course.
   *
   * @param courseName the name of the course to delete
   */
  @DeleteMapping("/delete")
  public ResponseEntity<Void> deleteCourse(@RequestParam String courseName,
      @RequestParam Long adminId) {
    Course course = new Course();
    course.setCourseName(courseName); // Create a course entity with the given name
    courseService.deleteCourse(course, adminId); // Call the service to delete the course
    return ResponseEntity.ok().build();
  }

  /**
   * Get all courses.
   *
   * @param adminId the ID of the admin getting all courses
   * @return a list of all courses
   */
  @GetMapping("/all")
  public ResponseEntity<List<CourseDto>> getAllCourses(@RequestParam Long adminId) {
    List<Course> courses = courseService.getAllCourses(adminId);
    List<CourseDto> courseDtos = courses.stream().map(CourseDto::new).collect(Collectors.toList());
    return ResponseEntity.ok(courseDtos);
  }

}
