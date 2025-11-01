package uk.ac.ucl.comp0010.dto;

import uk.ac.ucl.comp0010.model.Assessment;

/**
 * Data Transfer Object for Assessment.
 */
public class AssessmentDto {
  private Long id;
  private String name;
  private Double weight;
  private String feedback;
  private String moduleCode;

  public AssessmentDto() {}
  /**
   * Constructor for assessmentDto.
   *
   * @param assessment The assessment to be converted to Dto
   */
  
  public AssessmentDto(Assessment assessment) {
    this.id = assessment.getId();
    this.name = assessment.getName();
    this.weight = assessment.getWeight();
    this.feedback = assessment.getFeedback();
    this.moduleCode = assessment.getModule() != null ? assessment.getModule().getCode() : null;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Double getWeight() {
    return weight;
  }

  public void setWeight(Double weight) {
    this.weight = weight;
  }

  public String getFeedback() {
    return feedback;
  }

  public void setFeedback(String feedback) {
    this.feedback = feedback;
  }

  public String getModuleCode() {
    return moduleCode;
  }

  public void setModuleCode(String moduleCode) {
    this.moduleCode = moduleCode;
  }

  /**
   * Convert AssessmentDto to Assessment.
   *
   * @return Assessment
   */
  public Assessment toAssessment() {
    Assessment assessment = new Assessment();
    assessment.setId(this.id);
    assessment.setWeight(this.weight);
    assessment.setFeedback(this.feedback);
    assessment.setName(this.name);
    return assessment;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
