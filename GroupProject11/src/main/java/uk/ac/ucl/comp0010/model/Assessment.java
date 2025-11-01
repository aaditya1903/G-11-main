package uk.ac.ucl.comp0010.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import uk.ac.ucl.comp0010.exception.InvalidDataException;

/**
 * A class represents an assessment.
 */
@Entity
@Table(name = "assessment")
public class Assessment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "name")
  private String name;

  @Column(name = "weight")
  private Double weight;

  @Column(name = "feedback")
  private String feedback;

  @ManyToOne
  @JoinColumn(name = "module_code")
  private Module module;

  @OneToMany(mappedBy = "assessment")
  private List<StudentAssessment> studentAssessments;

  public Double getWeight() {
    return weight;
  }

  /**
   * Set the weight.
   *
   * @param weight the weight
   * @throws InvalidDataException if the weight is invalid
   */
  public void setWeight(Double weight) {
    if (weight == null || weight < 0 || weight > 100) {
      throw new InvalidDataException("Weight must be between 0 and 100.");
    }
    this.weight = weight;
  }

  public String getFeedback() {
    return feedback;
  }

  /**
   * Set the feedback.
   *
   * @param feedback the feedback
   * @throws InvalidDataException if the feedback is invalid
   */
  public void setFeedback(String feedback) {
    if (feedback != null && feedback.length() > 1250) {
      throw new InvalidDataException("Feedback cannot exceed 1250 characters.");
    }
    this.feedback = feedback;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Module getModule() {
    return module;
  }

  public void setModule(Module module) {
    this.module = module;
  }

  public List<StudentAssessment> getStudentAssessments() {
    return studentAssessments;
  }

  public void setStudentAssessments(List<StudentAssessment> studentAssessments) {
    this.studentAssessments = studentAssessments;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}

