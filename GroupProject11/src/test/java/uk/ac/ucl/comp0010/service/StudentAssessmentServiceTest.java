package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import uk.ac.ucl.comp0010.enums.AccountType;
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

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class StudentAssessmentServiceTest {

  @Mock
  private StudentAssessmentRepository studentAssessmentRepository;

  @Mock
  private RegistrationRepository registrationRepository;

  @Mock
  private AssessmentRepository assessmentRepository;

  @Mock
  private ModuleRepository moduleRepository;

  @Mock
  private AccountRepository accountRepository;

  @InjectMocks
  private StudentAssessmentService studentAssessmentService;

  private Account student;
  private Account admin;
  private Account professor;

  @BeforeEach
  void setUp() {
    // Initialize test data
    student = new Account();
    student.setId(1L);
    student.setAccountType(AccountType.STUDENT);
    admin = new Account();
    admin.setId(2L);
    admin.setAccountType(AccountType.ADMIN);
    professor = new Account();
    professor.setId(3L);
    professor.setAccountType(AccountType.PROFESSOR);
  }

  /**
   * Test that a professor can only create a student assessment for their student.
   */
  @Test
  void testProfessorCanCreateStudentAssessment() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(professor);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setId(1L);
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);

    // Mocking behaviour
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.save(any(StudentAssessment.class))).thenReturn(
        studentAssessment);
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });


    long studentAssessmentId = studentAssessmentService.createStudentAssessment(studentAssessment,
        3L);

    // Verify
    assertEquals(1L, studentAssessmentId);
  }

  /**
   * Test that a professor cannot create a student assessment for a student in a different module.
   */
  @Test
  void testProfessorCannotCreateStudentAssessmentForDifferentModule() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(admin);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);

    // Mocking behaviour
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.save(any(StudentAssessment.class))).thenReturn(
        studentAssessment);
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });

    // Verify
    assertThrows(UnauthorisedAccessException.class, () -> {
      studentAssessmentService.createStudentAssessment(studentAssessment, 3L);
    });
  }

  /**
   * Test that a professor can update a student assessment for their student.
   */
  @Test
  void testProfessorCanUpdateStudentAssessment() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(professor);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behaviour
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.of(studentAssessment));
    when(studentAssessmentRepository.save(any(StudentAssessment.class))).thenReturn(
        studentAssessment);
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });

    studentAssessment.setScore(80.0f);
    studentAssessment.setIndividualFeedback("Good job!");

    StudentAssessment updatedSA = studentAssessmentService.updateStudentAssessment(
        studentAssessment, 3L);

    // Verify
    assertEquals(80.0f, updatedSA.getScore());
    assertEquals("Good job!", updatedSA.getIndividualFeedback());
  }

  /**
   * Test that a professor cannot update a student assessment for a student in a different module.
   */
  @Test
  void testProfessorCannotUpdateStudentAssessmentForOtherStudent() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(admin);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behaviour
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.of(studentAssessment));
    when(studentAssessmentRepository.save(any(StudentAssessment.class))).thenReturn(
        studentAssessment);
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });

    studentAssessment.setScore(80.0f);
    studentAssessment.setIndividualFeedback("Good job!");

    assertThrows(UnauthorisedAccessException.class, () -> {
      studentAssessmentService.updateStudentAssessment(studentAssessment, 3L);
    });
  }

  /**
   * Test that a professor can delete a student assessment for their student.
   */
  @Test
  void testProfessorCanDeleteStudentAssessment() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(professor);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behaviour
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.of(studentAssessment));
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });

    studentAssessmentService.deleteStudentAssessment(1L, 3L);

    // Verify that the delete method was called
    verify(studentAssessmentRepository).deleteById(1L);
  }

  /**
   * Test that a professor cannot delete a student assessment for a student in a different module.
   */
  @Test
  void testProfessorCannotDeleteStudentAssessmentForOtherStudent() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(admin);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behaviour
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.of(studentAssessment));
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });

    // Verify
    assertThrows(UnauthorisedAccessException.class, () -> {
      studentAssessmentService.deleteStudentAssessment(1L, 3L);
    });
  }

  /**
   * Test that a professor can get a list of student assessments for their module.
   */
  @Test
  void testProfessorCanGetStudentAssessmentsForModule() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(professor);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behaviour
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(studentAssessmentRepository.findAllByAssessment(assessment)).thenReturn(
        new ArrayList<StudentAssessment>() {
          {
            add(studentAssessment);
          }
        });
    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.of(studentAssessment));
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(studentAssessmentRepository.findAllByRegistration(registration)).thenReturn(
        new ArrayList<StudentAssessment>() {
          {
            add(studentAssessment);
          }
        });
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });
    when(moduleRepository.findByModuleLead(professor)).thenReturn(
        new ArrayList<Module>() {
          {
            add(module);
          }
        });
    when(registrationRepository.findByModule(module)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });

    // Verify
    assertEquals(1, studentAssessmentService.getStudentAssessmentsForModule("COMP0010", 3L).size());
  }
  @Test
  void testProfessorCannotGetStudentAssessmentsForModule() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(admin);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behavior
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module)); // Module exists
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor)); // Professor exists
    when(moduleRepository.findByModuleLead(professor)).thenReturn(new ArrayList<>()); // Professor does not lead any module

    // Verify
    assertThrows(UnauthorisedAccessException.class, () -> {
      studentAssessmentService.getStudentAssessmentsForModule("COMP0010", 3L);
    });
  }

  @Test
  void testGetProfessorModule_NoMatchingModuleCode_ThrowsException() {
    Account professor = new Account();
    professor.setId(3L);

    Module module1 = new Module();
    module1.setCode("CS101");
    module1.setModuleLead(professor);

    Module module2 = new Module();
    module2.setCode("CS102");
    module2.setModuleLead(professor);

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(moduleRepository.findByModuleLead(professor)).thenReturn(List.of(module1, module2));

    Exception exception = assertThrows(UnauthorisedAccessException.class, () -> {
      studentAssessmentService.getStudentAssessmentsForModule("COMP0010", 3L);
    });

    assertEquals("Professor does not lead module.", exception.getMessage());
  }


  /**
   * Test that a student can get a list of their student assessments.
   */
  @Test
  void testStudentCanGetStudentAssessments() {
    Registration registration = new Registration();
    Module module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(professor);
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    Assessment assessment = new Assessment();
    assessment.setModule(module);

    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setId(1L);

    // Mocking behaviour
    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.of(studentAssessment));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(
        new ArrayList<Registration>() {
          {
            add(registration);
          }
        });
    when(studentAssessmentRepository.findAllByRegistration(registration)).thenReturn(
        new ArrayList<StudentAssessment>() {
          {
            add(studentAssessment);
          }
        });

    // Verify
    assertEquals(1, studentAssessmentService.
        getStudentAssessmentsForStudent(1L).size());
  }

  @Test
  public void testGetRegistration_Success() {
    Registration registration = new Registration();
    when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));

    Registration result = studentAssessmentService.getRegistration(1L);

    assertEquals(registration, result);
  }

  @Test
  public void testGetRegistration_NotFound() {
    when(registrationRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      studentAssessmentService.getRegistration(1L);
    });
  }

  @Test
  public void testGetAssessment_Success() {
    Assessment assessment = new Assessment();
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));

    Assessment result = studentAssessmentService.getAssessment(1L);

    assertEquals(assessment, result);
  }

  @Test
  public void testGetAssessment_NotFound() {
    when(assessmentRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      studentAssessmentService.getAssessment(1L);
    });
  }

  @Test
  void testUpdateStudentAssessment_NotFound() {
    StudentAssessment studentAssessment = new StudentAssessment();
    studentAssessment.setId(1L);

    when(studentAssessmentRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      studentAssessmentService.updateStudentAssessment(studentAssessment, 3L);
    });
  }
}
