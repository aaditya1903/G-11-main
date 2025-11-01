package uk.ac.ucl.comp0010.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.AssessmentRepository;
import uk.ac.ucl.comp0010.repository.CourseRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.RegistrationRepository;
import uk.ac.ucl.comp0010.repository.StudentAssessmentRepository;

/**
 * A service manages Module.
 */

@Service
public class ModuleService {

  @Autowired
  private ModuleRepository moduleRepository;

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private AssessmentRepository assessmentRepository;

  @Autowired
  private RegistrationRepository registrationRepository;

  @Autowired
  private StudentAssessmentRepository studentAssessmentRepository;
  @Autowired
  private CourseRepository courseRepository;

  private void ensureAdminPrivileges(Long accountId) {
    Account account = accountRepository.findById(accountId)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
    if (account.getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins are authorized to perform this action.");
    }
  }

  /**
   * Retrieves all modules.
   *
   * @param accountId The ID of the admin account requesting the modules.
   * @return A list of all modules.
   */

  public List<Module> getAllModules(Long accountId) {
    ensureAdminPrivileges(accountId);
    return (List<Module>) moduleRepository.findAll();
  }

  /**
   * Retrieves modules the student is enrolled in.
   *
   * @param accountId The ID of the student account.
   * @return A list of enrolled modules.
   */

  public List<Module> getEnrolledModules(Long accountId) {
    Account account = accountRepository.findById(accountId)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
    if (account.getAccountType() != AccountType.STUDENT) {
      throw new UnauthorisedAccessException("Only students can view enrolled modules.");
    }
    List<Registration> registrations = account.getRegistrations();
    ArrayList<Module> modules = new ArrayList<Module>();
    for (Registration registration : registrations) {
      modules.add(registration.getModule());
    }
    return modules;
  }

  /**
   * Retrieves modules taught by a professor.
   *
   * @param accountId The ID of the professor account.
   * @return A list of modules taught by the professor.
   */

  public List<Module> getModulesForProfessor(long accountId) {
    Account account = accountRepository.findById(accountId)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
    if (account.getAccountType() != AccountType.PROFESSOR) {
      throw new UnauthorisedAccessException("Only professors can view their modules.");
    }
    return moduleRepository.findByModuleLead(account);
  }

  /**
   * Creates a new module.
   *
   * @param accountId The ID of the admin account creating the module.
   * @param module The module to be created.
   * @return The created module.
   */

  public Module createModule(Long accountId, Module module) {
    ensureAdminPrivileges(accountId);
    if (module.getCourseName() == null || module.getCourseName().getCourseName().isEmpty()) {
      throw new IllegalArgumentException("Course name is required.");
    }
    if (moduleRepository.findByCode(module.getCode()).isPresent()) {
      throw new IllegalArgumentException(
          "Module with code " + module.getCode() + " already exists.");
    }
    return moduleRepository.save(module);
  }

  /**
   * Updates an existing module.
   *
   * @param accountId The ID of the admin account performing the update.
   * @param moduleCode The code of the module to update.
   * @param updatedModule The updated module information.
   * @param moduleLeadId The ID of the module lead's account.
   * @param courseName The name of the course that the module is a part of.
   * @return The updated module.
   */

  public Module updateModule(Long accountId, String moduleCode, Module updatedModule,
      Long moduleLeadId, String courseName) {
    ensureAdminPrivileges(accountId);

    Module existingModule = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new IllegalArgumentException("Module not found."));
    existingModule.setName(updatedModule.getName());
    existingModule.setMnc(updatedModule.getMnc());

    if (courseName != null) {
      Course course = courseRepository.findById(courseName)
          .orElseThrow(() -> new IllegalArgumentException("Course not found."));
      existingModule.setCourseName(course);
    }

    if (moduleLeadId != null) {
      Account moduleLead = accountRepository.findById(moduleLeadId)
          .orElseThrow(() -> new IllegalArgumentException("Module lead not found."));
      if (moduleLead.getAccountType() != AccountType.PROFESSOR) {
        throw new IllegalArgumentException(
            "Account with ID " + moduleLeadId + " is not a professor.");
      }
      existingModule.setModuleLead(moduleLead);
    }

    return moduleRepository.save(existingModule);
  }

  /**
   * Deletes a module by its code.
   *
   * @param accountId The ID of the admin account performing the deletion.
   * @param moduleCode The code of the module to delete.
   */

  public void deleteModule(Long accountId, String moduleCode) {
    ensureAdminPrivileges(accountId);

    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new IllegalArgumentException("Module not found."));
    moduleRepository.delete(module);
  }

  /**
   * Retrieves a student's mark for a specific module.
   *
   * @param moduleCode The code of the module.
   * @param accountId The ID of the student account.
   * @return The calculated final mark for the module.
   */

  public Double getStudentMark(String moduleCode, Long accountId) {
    double mark = 0.0;
    double maxScore;
    Account account = accountRepository.findById(accountId).orElseThrow();
    Module module = moduleRepository.findByCode(moduleCode).orElseThrow();
    List<Assessment> assessments = assessmentRepository.findByModule(module);
    Registration registration = registrationRepository.findByStudentAndModule(account, module);
    for (Assessment assessment : assessments) {
      maxScore = 0.0;
      List<StudentAssessment> studentAssessments =
          studentAssessmentRepository.findAllByRegistrationAndAssessment(registration, assessment);
      for (StudentAssessment studentAssessment : studentAssessments) {
        maxScore = Math.max(studentAssessment.getScore(), maxScore);
      }
      mark += ((assessment.getWeight() * maxScore) / 100);
    }

    return mark;
  }

  /**
   * Retrieves a module by its code.
   *
   * @param moduleCode The module code of the module to retrieve.
   * @return The module with the given code.
   */
  public Module findByCode(String moduleCode) {
    return moduleRepository.findByCode(moduleCode).orElseThrow();
  }

  /**
   * Retrieves statistical data (min, max, average) for a module's marks.
   *
   * @param professorId The ID of the professor account requesting the statistics.
   * @param moduleCode The code of the module.
   * @return A Statistics object containing average, min, and max marks.
   */

  public Statistics getModuleStatistics(Long professorId, String moduleCode) {
    // Validate professor account
    Account professor = accountRepository.findById(professorId)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
    if (professor.getAccountType() != AccountType.PROFESSOR) {
      throw new UnauthorisedAccessException("Only professors can view module statistics.");
    }

    // Validate module
    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new IllegalArgumentException("Module not found."));

    // Find registrations for the module
    List<Registration> registrations = registrationRepository.findByModule(module);
    if (registrations.isEmpty()) {
      throw new IllegalArgumentException("No students enrolled in the module.");
    }

    // Find assessments for the module
    List<Assessment> assessments = assessmentRepository.findByModule(module);
    if (assessments.isEmpty()) {
      throw new IllegalArgumentException("No assessments found for the module.");
    }

    // Initialize variables for statistics calculation
    double totalScore = 0;
    double minScore = Double.MAX_VALUE;
    double maxScore = Double.MIN_VALUE;
    int studentCount = registrations.size();

    // Iterate through each student registration
    for (Registration registration : registrations) {
      double studentTotalScore = 0;
      double totalWeight = 0;

      // Calculate the total score for the student across all assessments
      for (Assessment assessment : assessments) {
        List<StudentAssessment> studentAssessments = studentAssessmentRepository
            .findAllByRegistrationAndAssessment(registration, assessment);

        // Find the maximum score for this assessment among all attempts
        double maxAssessmentScore = 0;
        for (StudentAssessment studentAssessment : studentAssessments) {
          maxAssessmentScore = Math.max(maxAssessmentScore, studentAssessment.getScore());
        }

        double weight = assessment.getWeight(); // Assume weight is a field in Assessment

        // Accumulate the weighted score
        studentTotalScore += maxAssessmentScore * weight;
        totalWeight += weight;
      }

      // Calculate the weighted average score for the student
      if (totalWeight > 0) {
        studentTotalScore /= totalWeight;
      }

      // Update min and max scores based on student's overall performance
      minScore = Math.min(minScore, studentTotalScore);
      maxScore = Math.max(maxScore, studentTotalScore);

      // Add the student's total score to the overall total score for averaging
      totalScore += studentTotalScore;
    }

    // Calculate the average score across all students
    double average = totalScore / studentCount;

    return new Statistics(average, minScore, maxScore);
  }




  /**
   * Retrieves the module lead from an account ID.
   *
   * @param moduleLeadId The ID of the module lead account.
   * @return The module lead account.
   */

  public Account getModuleLeadFromId(Long moduleLeadId) {
    Account account = accountRepository.findById(moduleLeadId).orElseThrow(
        () -> new IllegalArgumentException("Module lead with ID " + moduleLeadId + " not found."));
    if (account.getAccountType() != AccountType.PROFESSOR) {
      throw new IllegalArgumentException(
          "Account with ID " + moduleLeadId + " is not a professor.");
    }
    return account;
  }

  /**
   * A class representing statistics data for a module.
   */

  public static class Statistics {
    private final double average;
    private final double min;
    private final double max;

    /**
     * Creates a new Statistics object.
     *
     * @param average The average mark.
     * @param min The minimum mark.
     * @param max The maximum mark.
     */
    public Statistics(double average, double min, double max) {
      this.average = average;
      this.min = min;
      this.max = max;
    }

    public double getAverage() {
      return average;
    }

    public double getMin() {
      return min;
    }

    public double getMax() {
      return max;
    }
  }

}
