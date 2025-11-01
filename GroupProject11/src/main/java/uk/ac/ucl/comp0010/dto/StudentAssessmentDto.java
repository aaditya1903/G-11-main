package uk.ac.ucl.comp0010.dto;

import uk.ac.ucl.comp0010.model.StudentAssessment;

/**
 * StudentAssessmentDto to handle student assessment data transfer objects.
 */
public class StudentAssessmentDto {
  private Long id;
  private Float score;
  private String individualFeedback;
  private Long registrationId;
  private Long assessmentId;
  private Long studentId;

  public StudentAssessmentDto() {}

  /**
   * Constructor for StudentAssessmentDto.
   *
   * @param studentAssessment A student assessment
   */
  public StudentAssessmentDto(StudentAssessment studentAssessment) {
    this.id = studentAssessment.getId();
    this.score = studentAssessment.getScore();
    this.individualFeedback = studentAssessment.getIndividualFeedback();
    this.assessmentId =
        studentAssessment.getAssessment() != null ? studentAssessment.getAssessment().getId()
            : null;
    this.registrationId = studentAssessment.getRegistration() != null
        ? studentAssessment.getRegistration().getId()
        : null;
    this.studentId = studentAssessment.getRegistration() != null
        ? studentAssessment.getRegistration().getStudent().getId()
        : null;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Float getScore() {
    return score;
  }

  public void setScore(Float score) {
    this.score = score;
  }

  public String getIndividualFeedback() {
    return individualFeedback;
  }

  public void setIndividualFeedback(String individualFeedback) {
    this.individualFeedback = individualFeedback;
  }

  /**
   * Convert StudentAssessmentDto to StudentAssessment.
   *
   * @return StudentAssessment
   */
  public StudentAssessment toStudentAssessment() {
    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setId(this.id);
    studentAssessment.setScore(this.score);
    studentAssessment.setIndividualFeedback(this.individualFeedback);
    return studentAssessment;
  }

  public Long getRegistrationId() {
    return registrationId;
  }

  public void setRegistrationId(Long registrationId) {
    this.registrationId = registrationId;
  }

  public Long getAssessmentId() {
    return assessmentId;
  }

  public void setAssessmentId(Long assessmentId) {
    this.assessmentId = assessmentId;
  }

  public Long getStudentId() {
    return studentId;
  }

  public void setStudentId(Long studentId) {
    this.studentId = studentId;
  }
}
