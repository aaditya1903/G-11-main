package uk.ac.ucl.comp0010.dto;

import java.util.List;
import uk.ac.ucl.comp0010.model.Module;

/**
 * Data Transfer Object for Module.
 */
public class ModuleDto {
  private String code;
  private String name;
  private Boolean moduleNonCondonable;
  private String courseName;
  private Long moduleLeadId;
  private List<AssessmentDto> assessments;

  /**
   * Default constructor for ModuleDto.
   */
  public ModuleDto() {}

  /**
   * Constructor for ModuleDto.
   *
   * @param module The module to be converted to Dto
   */
  public ModuleDto(Module module) {
    this.code = module.getCode();
    this.name = module.getName();
    this.moduleNonCondonable = module.getMnc();
    this.courseName =
        module.getCourseName() != null ? module.getCourseName().getCourseName() : null;
    this.moduleLeadId =
        module.getModuleLead() != null ? module.getModuleLead().getId() : null;
    this.assessments =
        module.getAssessments() != null ? module.getAssessments().stream().map(AssessmentDto::new)
            .toList() : null;
  }

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Boolean getModuleNonCondonable() {
    return moduleNonCondonable;
  }

  public void setModuleNonCondonable(Boolean moduleNonCondonable) {
    this.moduleNonCondonable = moduleNonCondonable;
  }

  public String getCourseName() {
    return courseName;
  }

  public void setCourseName(String courseName) {
    this.courseName = courseName;
  }

  public Long getModuleLeadId() {
    return moduleLeadId;
  }

  public void setModuleLeadId(Long moduleLeadId) {
    this.moduleLeadId = moduleLeadId;
  }

  /**
   * Convert ModuleDto to Module.
   *
   * @return Module
   */
  public Module toModule() {
    Module module = new Module();
    module.setCode(this.code);
    module.setName(this.name);
    module.setMnc(this.moduleNonCondonable);
    return module;
  }

  public List<AssessmentDto> getAssessments() {
    return assessments;
  }

  public void setAssessments(List<AssessmentDto> assessments) {
    this.assessments = assessments;
  }
}
