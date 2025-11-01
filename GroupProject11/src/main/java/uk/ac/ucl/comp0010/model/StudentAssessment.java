package uk.ac.ucl.comp0010.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.InvalidDataException;


/**
 * A class represents a student assessment. It contains the score and feedback of a student in an
 * assessment.
 */
@Entity
@Table(name = "student_assessment")
public class StudentAssessment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "score")
  private Float score;

  @Column(name = "individual_feedback")
  private String individualFeedback;

  @ManyToOne
  @JoinColumn(name = "registration_id")
  private Registration registration;

  @ManyToOne
  @JoinColumn(name = "assessment_id")
  private Assessment assessment;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Float getScore() {
    return score;
  }

  /**
   * Set the score.
   *
   * @param score the score
   * @throws InvalidDataException if the score is invalid
   */
  public void setScore(Float score) {
    if (score == null || score < 0 || score > 100) {
      throw new InvalidDataException("Score must be between 0 and 100.");
    }
    this.score = score;
  }

  public String getIndividualFeedback() {
    return individualFeedback;
  }

  /**
   * Set the individual feedback.
   *
   * @param individualFeedback the individual feedback
   * @throws IllegalArgumentException if the feedback is empty
   */
  public void setIndividualFeedback(String individualFeedback) {
    if (individualFeedback == null || individualFeedback.trim().isEmpty()) {
      throw new IllegalArgumentException("Feedback cannot be empty.");
    }
    this.individualFeedback = individualFeedback;
  }

  public Registration getRegistration() {
    return registration;
  }

  public void setRegistration(Registration registration) {
    this.registration = registration;
  }

  public Assessment getAssessment() {
    return assessment;
  }

  public void setAssessment(Assessment assessment) {
    this.assessment = assessment;
  }
}

