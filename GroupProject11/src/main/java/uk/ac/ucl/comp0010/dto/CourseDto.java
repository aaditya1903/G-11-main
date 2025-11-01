package uk.ac.ucl.comp0010.dto;

import java.util.List;
import java.util.stream.Collectors;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;

/**
 * CourseDto to handle course data transfer objects.
 */
public class CourseDto {

  private String courseName;
  private List<String> modules;

  public CourseDto() {
  }

  /**
   * Constructor for CourseDto.
   *
   * @param course Course object.
   */
  public CourseDto(Course course) {
    this.courseName = course.getCourseName();
    this.modules = course.getModules() != null
        ? course.getModules().stream()
        .map(Module::getName)
        .collect(Collectors.toList())
        : null;
  }


  public String getCourseName() {
    return courseName;
  }

  public void setCourseName(String courseName) {
    this.courseName = courseName;
  }

  public List<String> getModules() {
    return modules;
  }

  public void setModules(List<String> modules) {
    this.modules = modules;
  }
}
