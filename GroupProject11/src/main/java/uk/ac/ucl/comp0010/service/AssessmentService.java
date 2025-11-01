package uk.ac.ucl.comp0010.service;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.AssessmentRepository;

/**
 * A service manages Assessment.
 */

@Service
public class AssessmentService {

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private AssessmentRepository assessmentRepository;

  /**
   * Creates an assessment.
   *
   * @param accountId The ID of the professor.
   * @param assessment The assessment that needs to be created.
   * @return The created assessment.
   */

  public Assessment createAssessment(Long accountId, Assessment assessment) {
    Account account = checkProfessorAccess(accountId);

    List<Assessment> currentAssessments = assessmentRepository.findByModule(assessment.getModule());
    double totalWeight = currentAssessments.stream().mapToDouble(Assessment::getWeight).sum()
        + assessment.getWeight();

    if (totalWeight > 100) {
      throw new IllegalArgumentException("Total weight of assessments cannot exceed 100%");
    }

    return assessmentRepository.save(assessment);
  }

  private Account checkProfessorAccess(Long accountId) {
    Account account = accountRepository.findById(accountId)
        .orElseThrow(() -> new IllegalArgumentException("Account not found"));

    if (account.getAccountType() != AccountType.PROFESSOR) {
      throw new IllegalArgumentException("Only professors can perform this action");
    }
    return account;
  }

  /**
   * Deletes an assessment.
   *
   * @param accountId The ID of the professor.
   * @param assessmentId The assessment that needs to be deleted.
   */

  public void deleteAssessment(Long accountId, Long assessmentId) {
    checkProfessorAccess(accountId);
    Assessment assessment = assessmentRepository.findById(assessmentId)
        .orElseThrow(() -> new IllegalArgumentException("Assessment not found"));
    assessmentRepository.deleteById(assessmentId);
  }

  /**
   * Updates a created assessment.
   *
   * @param accountId The ID of the professor.
   * @param assessmentId The ID of the assessment that needs to be updated.
   * @param updatedAssessment The assessment that the current assessment should be.
   * @return The updated assessment.
   */

  public Assessment updateAssessment(Long accountId, Long assessmentId,
      Assessment updatedAssessment) {
    checkProfessorAccess(accountId);
    Assessment existingAssessment = assessmentRepository.findById(assessmentId)
        .orElseThrow(() -> new IllegalArgumentException("Assessment not found"));

    List<Assessment> currentAssessments =
        assessmentRepository.findByModule(updatedAssessment.getModule()).stream()
            .filter(a -> !a.getId().equals(assessmentId)).collect(Collectors.toList());

    double totalWeight = currentAssessments.stream().mapToDouble(Assessment::getWeight).sum()
        + updatedAssessment.getWeight();

    if (totalWeight > 100) {
      throw new IllegalArgumentException("Total weight of assessments cannot exceed 100%");
    }
    existingAssessment.setName(updatedAssessment.getName());
    existingAssessment.setWeight(updatedAssessment.getWeight());
    existingAssessment.setFeedback(updatedAssessment.getFeedback());
    return assessmentRepository.save(existingAssessment);
  }

  /**
   * Gets all assessments for a given module.
   *
   * @param accountId The ID of the professor.
   * @param module All assessments will be returned for this module.
   * @return A list of all assessments in the module.
   */

  public List<Assessment> getAssessmentsForModule(Long accountId, Module module) {
    checkProfessorAccess(accountId);
    return assessmentRepository.findByModule(module);
  }

  /**
   * Gets statistics for an assessment.
   *
   * @param professorId The ID of the professor.
   * @param assessmentId The ID of the assessment.
   * @return A hashmap with the min, max, and average score of the assessment.
   */
  public HashMap<String, Double> getAssessmentStatistics(Long professorId, Long assessmentId) {
    checkProfessorAccess(professorId); // Ensure only professors can access this method

    Assessment assessment = assessmentRepository.findById(assessmentId)
        .orElseThrow(() -> new IllegalArgumentException("Assessment not found."));

    List<StudentAssessment> studentAssessments = assessment.getStudentAssessments();

    if (studentAssessments.isEmpty()) {
      throw new IllegalArgumentException("No student assessments found for this assessment.");
    }

    double min = Double.MAX_VALUE;
    double max = Double.MIN_VALUE;
    double sum = 0.0;

    List<Account> students = studentAssessments.stream().map(StudentAssessment::getRegistration)
        .map(Registration::getStudent).toList();

    for (Account student : students) {
      double maxForStudent = 0;
      List<StudentAssessment> studentAssessmentsForStudent = studentAssessments.stream()
          .filter(sa -> sa.getRegistration().getStudent().equals(student)).toList();
      for (StudentAssessment studentAssessment : studentAssessmentsForStudent) {
        double score = studentAssessment.getScore();
        maxForStudent = Math.max(maxForStudent, score);
      }
      min = Math.min(min, maxForStudent);
      max = Math.max(max, maxForStudent);
      sum += maxForStudent;
    }

    double average = sum / studentAssessments.size();

    HashMap<String, Double> stats = new HashMap<>();
    stats.put("min", min);
    stats.put("max", max);
    stats.put("average", average);

    return stats;
  }
}
