package uk.ac.ucl.comp0010.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.AssessmentRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.RegistrationRepository;
import uk.ac.ucl.comp0010.repository.StudentAssessmentRepository;

/**
 * Service for student assessments.
 */
@Service
public class StudentAssessmentService {

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private AssessmentRepository assessmentRepository;

  @Autowired
  private RegistrationRepository registrationRepository;

  @Autowired
  private StudentAssessmentRepository studentAssessmentRepository;

  @Autowired
  private ModuleRepository moduleRepository;

  private void checkProfessorStudentLink(long professorId, long studentId) {
    Account student = accountRepository.findById(studentId).orElseThrow();
    List<Registration> registrations = registrationRepository.findByStudent(student);
    List<Module> studentModules = new ArrayList<>();

    for (Registration registration : registrations) {
      studentModules.add(registration.getModule());
    }

    Account professor = accountRepository.findById(professorId).orElseThrow();
    for (Module module : studentModules) {
      if (module.getModuleLead() == professor) {
        return;
      }
    }

    throw new UnauthorisedAccessException("Professor does not have access to student.");
  }

  private Module getProfessorModule(long professorId, String moduleCode) {
    Account professor = accountRepository.findById(professorId).orElseThrow();
    List<Module> modules = moduleRepository.findByModuleLead(professor);

    for (Module m : modules) {
      if (m.getCode().equals(moduleCode)) {
        return m;
      }
    }

    throw new UnauthorisedAccessException("Professor does not lead module.");
  }

  public Registration getRegistration(long registrationId) {
    return registrationRepository.findById(registrationId)
        .orElseThrow(() -> new IllegalArgumentException("Registration not found."));
  }

  public Assessment getAssessment(long assessmentId) {
    return assessmentRepository.findById(assessmentId)
        .orElseThrow(() -> new IllegalArgumentException("Assessment not found."));
  }

  /**
   * Creates a student assessment.
   *
   * @param studentAssessment The student assessment to create.
   * @param professorId The ID of the professor creating the assessment.
   * @return The ID of the created student assessment.
   */
  public long createStudentAssessment(StudentAssessment studentAssessment, long professorId) {
    checkProfessorStudentLink(professorId,
        studentAssessment.getRegistration().getStudent().getId());

    return studentAssessmentRepository.save(studentAssessment).getId();
  }

  /**
   * Updates a student assessment.
   *
   * @param studentAssessment The student assessment to update.
   * @param professorId The ID of the professor updating the assessment.
   * @return The updated student assessment.
   */
  public StudentAssessment updateStudentAssessment(StudentAssessment studentAssessment,
      long professorId) {
    StudentAssessment existingStudentAssessment =
        studentAssessmentRepository.findById(studentAssessment.getId())
            .orElseThrow(() -> new IllegalArgumentException("Student assessment not found."));
    checkProfessorStudentLink(professorId,
        existingStudentAssessment.getRegistration().getStudent().getId());

    existingStudentAssessment.setScore(studentAssessment.getScore());
    existingStudentAssessment.setIndividualFeedback(studentAssessment.getIndividualFeedback());

    return studentAssessmentRepository.save(existingStudentAssessment);
  }

  /**
   * Deletes a student assessment.
   *
   * @param studentAssessmentId The ID of the student assessment to delete.
   * @param professorId The ID of the professor deleting the assessment.
   */
  public void deleteStudentAssessment(long studentAssessmentId, long professorId) {
    StudentAssessment studentAssessment =
        studentAssessmentRepository.findById(studentAssessmentId).orElseThrow();
    checkProfessorStudentLink(professorId,
        studentAssessment.getRegistration().getStudent().getId());

    studentAssessmentRepository.deleteById(studentAssessmentId);
  }

  /**
   * Gets all student assessments for a module.
   *
   * @param moduleCode The code of the module to get student assessments for.
   * @param professorId The ID of the professor getting the assessments.
   * @return A list of student assessments for the module.
   */
  public List<StudentAssessment> getStudentAssessmentsForModule(String moduleCode,
      long professorId) {
    Module module = getProfessorModule(professorId, moduleCode);
    Collection<Registration> registrations = registrationRepository.findByModule(module);
    List<StudentAssessment> studentAssessments = new ArrayList<>();

    for (Registration registration : registrations) {
      studentAssessments.addAll(studentAssessmentRepository.findAllByRegistration(registration));
    }

    return studentAssessments;
  }

  /**
   * Gets all student assessments for a student.
   *
   * @param studentId The ID of the student to get assessments for.
   * @return A list of student assessments for the student.
   */
  public List<StudentAssessment> getStudentAssessmentsForStudent(long studentId) {
    Account student = accountRepository.findById(studentId).orElseThrow();
    Collection<Registration> registrations = registrationRepository.findByStudent(student);
    List<StudentAssessment> studentAssessments = new ArrayList<>();

    for (Registration registration : registrations) {
      studentAssessments.addAll(studentAssessmentRepository.findAllByRegistration(registration));
    }

    return studentAssessments;
  }
}

