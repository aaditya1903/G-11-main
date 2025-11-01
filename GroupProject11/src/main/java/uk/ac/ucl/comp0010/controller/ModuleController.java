package uk.ac.ucl.comp0010.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.ModuleDto;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.service.CourseService;
import uk.ac.ucl.comp0010.service.ModuleService;
import uk.ac.ucl.comp0010.service.ModuleService.Statistics;

/**
 * ModuleController to handle module-related requests.
 */
@RestController
@RequestMapping("/module")
public class ModuleController {

  private final ModuleService moduleService;
  private final CourseService courseService;

  public ModuleController(ModuleService moduleService, CourseService courseService) {
    this.moduleService = moduleService;
    this.courseService = courseService;
  }

  @GetMapping
  public ResponseEntity<List<ModuleDto>> getAllModules(@RequestParam Long adminId) {
    List<Module> modules = moduleService.getAllModules(adminId);
    return ResponseEntity.ok(modules.stream().map(ModuleDto::new).toList());
  }

  /**
   * Add a module.
   *
   * @param adminId ID of the admin account
   * @param moduleDto ModuleDto
   * @return The added module through moduleDto
   */
  @PostMapping("/add")
  public ResponseEntity<ModuleDto> addModule(@RequestParam Long adminId,
      @RequestBody ModuleDto moduleDto) {
    Module module = moduleDto.toModule();
    Course course = courseService.getAllCourses(adminId).stream()
        .filter(c -> c.getCourseName().equals(moduleDto.getCourseName())).findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Course not found."));
    module.setCourseName(course);

    if (moduleDto.getModuleLeadId() != null) {
      module.setModuleLead(moduleService.getModuleLeadFromId(moduleDto.getModuleLeadId()));
    }
    return ResponseEntity.ok(new ModuleDto(moduleService.createModule(adminId, module)));
  }

  /**
   * Update a module.
   *
   * @param adminId ID of the admin account
   * @param moduleDto ModuleDto
   * @return The updated module through moduleDto
   */
  @PutMapping("/update")
  public ResponseEntity<ModuleDto> updateModule(@RequestParam Long adminId,
      @RequestBody ModuleDto moduleDto) {
    Module module = moduleDto.toModule();
    Module newModule = moduleService.updateModule(adminId, moduleDto.getCode(), module,
        moduleDto.getModuleLeadId(), moduleDto.getCourseName());
    return ResponseEntity
        .ok(new ModuleDto(newModule));
  }

  /**
   * Delete a module.
   *
   * @param adminId ID of the admin account
   * @param moduleCode Code of the module
   * @return ResponseEntity
   */
  @DeleteMapping("/delete")
  public ResponseEntity<Void> deleteModule(@RequestParam Long adminId,
      @RequestParam String moduleCode) {
    moduleService.deleteModule(adminId, moduleCode);
    return ResponseEntity.ok().build();
  }

  /**
   * Enroll a student to a module.
   *
   * @param studentId ID of the student account
   * @return A list of modules that the student is enrolled in
   */
  @GetMapping("/student")
  public ResponseEntity<List<ModuleDto>> getModulesForStudent(@RequestParam Long studentId) {
    List<Module> modules = moduleService.getEnrolledModules(studentId);
    return ResponseEntity.ok(modules.stream().map(ModuleDto::new).toList());
  }

  /**
   * Get modules for a professor.
   *
   * @param professorId ID of the professor account
   * @return A list of modules that the professor is teaching
   */
  @GetMapping("/professor")
  public ResponseEntity<List<ModuleDto>> getModulesForProfessor(@RequestParam Long professorId) {
    return ResponseEntity.ok(
        moduleService.getModulesForProfessor(professorId).stream().map(ModuleDto::new).toList());
  }

  /**
   * Get module statistics.
   *
   * @param professorId ID of the professor account
   * @param moduleCode Code of the module
   * @return Statistics of the module
   */
  @GetMapping("/stats")
  public ResponseEntity<Statistics> getModuleStatistics(@RequestParam Long professorId,
      @RequestParam String moduleCode) {
    return ResponseEntity.ok(moduleService.getModuleStatistics(professorId, moduleCode));
  }

  /**
   * Get the mark of a student in a module.
   *
   * @param moduleCode Code of the module
   * @param studentId ID of the student account
   * @return The mark of the student in the module
   */
  @GetMapping("/mark")
  public ResponseEntity<Double> getModuleMark(@RequestParam String moduleCode,
      @RequestParam Long studentId) {
    return ResponseEntity.ok(moduleService.getStudentMark(moduleCode, studentId));
  }
}
