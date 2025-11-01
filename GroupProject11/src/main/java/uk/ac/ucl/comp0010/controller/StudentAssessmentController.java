package uk.ac.ucl.comp0010.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.AccountDto;
import uk.ac.ucl.comp0010.dto.RegistrationDto;
import uk.ac.ucl.comp0010.dto.StudentAssessmentDto;
import uk.ac.ucl.comp0010.model.StudentAssessment;
import uk.ac.ucl.comp0010.service.StudentAssessmentService;

/**
 * RegistrationController to handle registration requests.
 */
@RestController
@RequestMapping("/student-assessment")
public class StudentAssessmentController {

  private final StudentAssessmentService studentAssessmentService;

  public StudentAssessmentController(StudentAssessmentService studentAssessmentService) {
    this.studentAssessmentService = studentAssessmentService;
  }

  /**
   * Add a student assessment.
   *
   * @param studentAssessmentDto The student assessment Dto to retrieve the information
   * @param professorId The account id of the professor
   * @return The student assessment id
   */
  @PostMapping("/add")
  public ResponseEntity<Long> addRegistration(
      @RequestBody StudentAssessmentDto studentAssessmentDto,
      @RequestParam Long professorId
  ) {
    StudentAssessment studentAssessment = studentAssessmentDto.toStudentAssessment();
    studentAssessment.setAssessment(
        studentAssessmentService.getAssessment(studentAssessmentDto.getAssessmentId()));
    studentAssessment.setRegistration(
        studentAssessmentService.getRegistration(studentAssessmentDto.getRegistrationId()));

    return ResponseEntity.ok(
        studentAssessmentService.createStudentAssessment(studentAssessment, professorId));
  }

  /**
   * Update a student assessment.
   *
   * @param studentAssessmentDto The student assessment Dto to retrieve the updated information
   * @param professorId The account id of the professor
   * @return The updated student assessment Dto
   */
  @PutMapping("/update")
  public ResponseEntity<StudentAssessmentDto> updateRegistration(
      @RequestBody StudentAssessmentDto studentAssessmentDto,
      @RequestParam Long professorId
  ) {
    StudentAssessment studentAssessment = studentAssessmentService.updateStudentAssessment(
        studentAssessmentDto.toStudentAssessment(), professorId);
    StudentAssessmentDto updatedStudentAssessmentDto = new StudentAssessmentDto(studentAssessment);

    return ResponseEntity.ok(updatedStudentAssessmentDto);
  }

  /**
   * Delete a student assessment.
   *
   * @param studentAssessmentId The student assessment id
   * @param professorId The account id of the professor
   * @return The void response entity
   */
  @DeleteMapping("/delete")
  public ResponseEntity<Void> deleteRegistration(
      @RequestParam Long studentAssessmentId,
      @RequestParam Long professorId
  ) {
    studentAssessmentService.deleteStudentAssessment(studentAssessmentId, professorId);

    return ResponseEntity.ok().build();
  }

  /**
   * Get all student assessments for a module.
   *
   * @param moduleCode the module code
   * @param professorId the professor id
   * @return The list of student assessments for the module
   */
  @GetMapping("/module")
  public ResponseEntity<List<StudentAssessmentDto>> getModule(
      @RequestParam String moduleCode,
      @RequestParam Long professorId
  ) {
    List<StudentAssessment> studentAssessments =
        studentAssessmentService.getStudentAssessmentsForModule(moduleCode, professorId);
    List<StudentAssessmentDto> studentAssessmentDtos = studentAssessments.stream()
        .map(StudentAssessmentDto::new).toList();

    return ResponseEntity.ok(studentAssessmentDtos);
  }

  /**
   * Get all student assessments for a student.
   *
   * @param studentId the student id
   * @return the student assessments
   */
  @GetMapping("/student")
  public ResponseEntity<List<StudentAssessmentDto>> getStudent(
      @RequestParam Long studentId
  ) {
    List<StudentAssessment> studentAssessments =
        studentAssessmentService.getStudentAssessmentsForStudent(studentId);
    List<StudentAssessmentDto> studentAssessmentDtos = studentAssessments.stream()
        .map(StudentAssessmentDto::new)
        .toList();

    return ResponseEntity.ok(studentAssessmentDtos);
  }
}
