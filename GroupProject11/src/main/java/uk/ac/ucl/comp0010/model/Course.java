package uk.ac.ucl.comp0010.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;

/**
 * A class represents a course.
 */
@Entity
@Table(name = "course")
public class Course {

  @Id
  @Column(name = "course_name")
  private String courseName;

  @OneToMany(mappedBy = "courseName", cascade = CascadeType.ALL)
  @JsonBackReference
  private List<Module> modules;

  public String getCourseName() {
    return courseName;
  }

  public void setCourseName(String courseName) {
    this.courseName = courseName;
  }

  public List<Module> getModules() {
    return modules;
  }

  public void setModules(List<Module> modules) {
    this.modules = modules;
  }
}
