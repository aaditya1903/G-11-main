package uk.ac.ucl.comp0010.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.model.Course;

/**
 * A class represents a module.
 */
@Entity
@Table(name = "module")
public class Module {

  @Id
  private String code;

  @Column(name = "name")
  private String name;

  @Column(name = "module_non_condonable")
  private Boolean moduleNonCondonable;

  @ManyToOne
  @JoinColumn(name = "course_name")
  private Course courseName;

  @ManyToOne
  @JoinColumn(name = "module_lead")
  private Account moduleLead;

  @OneToMany(mappedBy = "module", cascade = CascadeType.ALL)
  private List<Registration> registrations;

  @OneToMany(mappedBy = "module", cascade = CascadeType.ALL)
  private List<Assessment> assessments;

  public String getCode() {
    return code;
  }

  /**
   * Set the module code.
   *
   * @param code the module code
   * @throws IllegalArgumentException if the module code is empty
   */
  public void setCode(String code) {
    if (code == null || code.trim().isEmpty()) {
      throw new IllegalArgumentException("Module code cannot be empty.");
    }
    this.code = code;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Boolean getMnc() {
    return moduleNonCondonable;
  }

  public void setMnc(Boolean moduleNonCondonable) {
    this.moduleNonCondonable = moduleNonCondonable;
  }

  public Course getCourseName() {
    return courseName;
  }

  public void setCourseName(Course courseName) {
    this.courseName = courseName;
  }

  public Account getModuleLead() {
    return moduleLead;
  }

  public void setModuleLead(Account moduleLead) {
    this.moduleLead = moduleLead;
  }

  public List<Registration> getRegistrations() {
    return registrations;
  }

  public void setRegistrations(List<Registration> registrations) {
    this.registrations = registrations;
  }

  public List<Assessment> getAssessments() {
    return assessments;
  }

  /**
   * Set the assessments.
   *
   * @param assessments the assessments
   * @throws IllegalArgumentException if the total weight of assessments is not 100
   */
  public void setAssessments(List<Assessment> assessments) {
    if (assessments != null) {
      double totalWeight = assessments.stream().mapToDouble(Assessment::getWeight).sum();
      if (totalWeight != 100) {
        throw new IllegalArgumentException("Total weight of assessments must equal 100.");
      }
    }
    this.assessments = assessments != null ? assessments : new ArrayList<>();
  }


}

