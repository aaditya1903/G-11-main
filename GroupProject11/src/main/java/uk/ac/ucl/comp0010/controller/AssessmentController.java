package uk.ac.ucl.comp0010.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import uk.ac.ucl.comp0010.dto.AssessmentDto;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.service.AssessmentService;
import uk.ac.ucl.comp0010.service.ModuleService;

/**
 * AssessmentController to handle assessment-related requests.
 */
@RestController
@RequestMapping("/assessment")
public class AssessmentController {
  private final AssessmentService assessmentService;
  private final ModuleService moduleService;

  /**
   * Constructor for AssessmentController.
   *
   * @param assessmentService AssessmentService object
   * @param moduleService ModuleService object
   */
  public AssessmentController(AssessmentService assessmentService, ModuleService moduleService) {
    this.assessmentService = assessmentService;
    this.moduleService = moduleService;
  }

  /**
   * Get assessment statistics.
   *
   * @param assessmentId Assessment ID
   * @param professorId Account ID of the professor
   * @return Map of assessment statistics
   */
  @GetMapping("/stats")
  public ResponseEntity<Map<String, Double>> getAssessmentStats(@RequestParam Long assessmentId,
      @RequestParam Long professorId) {
    HashMap<String, Double> stats = assessmentService
        .getAssessmentStatistics(professorId, assessmentId);
    return ResponseEntity.ok(stats);
  }

  /**
   * Add an assessment.
   *
   * @param professorId Account ID of the professor
   * @param assessmentDto AssessmentDto object
   * @return The added assessment
   */
  @PostMapping("/add")
  public ResponseEntity<AssessmentDto> addAssessment(@RequestParam Long professorId,
      @RequestBody AssessmentDto assessmentDto) {
    Assessment assessmentObject = assessmentDto.toAssessment();
    Module module = moduleService.findByCode(assessmentDto.getModuleCode());
    assessmentObject.setModule(module);
    Assessment assessment =
        assessmentService.createAssessment(professorId, assessmentObject);
    return ResponseEntity.ok(new AssessmentDto(assessment));
  }

  /**
   * Update an assessment.
   *
   * @param assessmentId Assessment ID
   * @param professorId Account ID of the professor
   * @param assessmentDto AssessmentDto object
   * @return The updated assessment
   */
  @PutMapping("/update")
  public ResponseEntity<AssessmentDto> updateAssessment(@RequestParam Long assessmentId,
      @RequestParam Long professorId,
      @RequestBody AssessmentDto assessmentDto) {
    Assessment updatedAssessment = assessmentService.updateAssessment(professorId, assessmentId,
        assessmentDto.toAssessment());
    return ResponseEntity.ok(new AssessmentDto(updatedAssessment));
  }

  /**
   * Delete an assessment.
   *
   * @param assessmentId Assessment ID
   * @param professorId Account ID of the professor
   */
  @DeleteMapping("/delete")
  public ResponseEntity<Void> deleteAssessment(@RequestParam Long assessmentId,
      @RequestParam Long professorId) {
    assessmentService.deleteAssessment(professorId, assessmentId);
    return ResponseEntity.ok().build();
  }

  /**
   * Get assessments for a module.
   *
   * @param professorId Account ID of the professor
   * @param moduleCode Module code
   * @return List of assessments for the module
   */
  @GetMapping
  public ResponseEntity<List<AssessmentDto>> getAssessmentsForModule(
      @RequestParam Long professorId, @RequestParam String moduleCode) {
    Module module = moduleService.findByCode(moduleCode);
    List<Assessment> assessments = assessmentService.getAssessmentsForModule(professorId, module);
    return ResponseEntity.ok(assessments.stream().map(AssessmentDto::new).toList());
  }
}
