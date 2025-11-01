package uk.ac.ucl.comp0010.dto;

import uk.ac.ucl.comp0010.model.Registration;

/**
 * RegistrationDto to handle registration data transfer objects.
 */
public class RegistrationDto {

  private Long id;
  private Long studentId;
  private String moduleCode;

  public RegistrationDto() {
  }

  /**
   * Constructor for RegistrationDto.
   *
   * @param registration Registration
   */
  public RegistrationDto(Registration registration) {
    this.id = registration.getId();
    this.studentId = registration.getStudent() != null ? registration.getStudent().getId() : null;
    this.moduleCode = registration.getModule() != null ? registration.getModule().getCode() : null;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getStudentId() {
    return studentId;
  }

  public void setStudentId(Long studentId) {
    this.studentId = studentId;
  }

  public String getModuleCode() {
    return moduleCode;
  }

  public void setModuleCode(String moduleCode) {
    this.moduleCode = moduleCode;
  }
}
