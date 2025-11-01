package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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
 * Unit tests for the AssessmentService class.
 */
public class AssessmentServiceTest {

  @Mock
  private AssessmentRepository assessmentRepository;

  @Mock
  private AccountRepository accountRepository;

  @InjectMocks
  private AssessmentService assessmentService;

  private Account professorAccount;
  private Account studentAccount;
  private Module module;
  private Assessment assessment;

  @BeforeEach
  public void setUp() {
    MockitoAnnotations.openMocks(this);

    professorAccount = new Account();
    professorAccount.setId(1L);
    professorAccount.setAccountType(AccountType.PROFESSOR);

    studentAccount = new Account();
    studentAccount.setId(2L);
    studentAccount.setAccountType(AccountType.STUDENT);

    module = new Module();
    module.setCode("CS101");
    module.setName("Introduction to Computer Science");
    module.setModuleLead(professorAccount);

    assessment = new Assessment();
    assessment.setId(1L);
    assessment.setWeight(20.0);
    assessment.setFeedback("Good work.");
    assessment.setModule(module);
  }

  @Test
  public void testProfessorCanCreateAssessment() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.save(assessment)).thenReturn(assessment);

    Assessment createdAssessment = assessmentService.createAssessment(1L, assessment);

    assertNotNull(createdAssessment);
    assertEquals(20.0, createdAssessment.getWeight());
    verify(assessmentRepository, times(1)).save(assessment);
  }

  @Test
  public void testNonProfessorCannotCreateAssessment() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.createAssessment(2L, assessment);
    });

    verify(assessmentRepository, never()).save(any(Assessment.class));
  }

  @Test
  void testCreateAssessmentTotalWeightExceeds100() {
    Account professor = new Account();
    professor.setId(3L);
    professor.setAccountType(AccountType.PROFESSOR);

    Module module = new Module();
    module.setCode("COMP0010");

    Assessment existingAssessment = new Assessment();
    existingAssessment.setModule(module);
    existingAssessment.setWeight(60.0);

    Assessment newAssessment = new Assessment();
    newAssessment.setModule(module);
    newAssessment.setWeight(50.0); // Combined weight exceeds 100

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(assessmentRepository.findByModule(module)).thenReturn(List.of(existingAssessment));

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.createAssessment(3L, newAssessment);
    });

    assertEquals("Total weight of assessments cannot exceed 100%", exception.getMessage());
  }

  @Test
  public void testCreateAssessmentInvalidProfessor() {
    Account professor = new Account();
    professor.setId(4L);
    professor.setAccountType(AccountType.PROFESSOR);
    when(accountRepository.findById(4L)).thenReturn(Optional.of(professor));

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.createAssessment(5L, assessment);
    });

    assertEquals("Account not found", exception.getMessage());
  }


  @Test
  public void testProfessorCanUpdateAssessment() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
    when(assessmentRepository.save(assessment)).thenReturn(assessment);

    Assessment updatedAssessment = assessmentService.updateAssessment(1L, 1L, assessment);

    assertNotNull(updatedAssessment);
    assertEquals(20.0, updatedAssessment.getWeight());
    verify(assessmentRepository, times(1)).save(assessment);
  }

  @Test
  public void testNonProfessorCannotUpdateAssessment() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.updateAssessment(2L, 1L, assessment);
    });

    verify(assessmentRepository, never()).save(any(Assessment.class));
  }

  @Test
  public void testUpdateAssessmentNonExistent() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.updateAssessment(1L, 1L, assessment);
    });

    assertEquals("Assessment not found", exception.getMessage());
  }

  @Test
  public void testUpdateAssessmentTotalWeightExceeds100() {
    Account professor = new Account();
    professor.setId(3L);
    professor.setAccountType(AccountType.PROFESSOR);

    Module module = new Module();
    module.setCode("COMP0010");

    Assessment existingAssessment1 = new Assessment();
    existingAssessment1.setId(1L);
    existingAssessment1.setModule(module);
    existingAssessment1.setWeight(20.0);

    Assessment existingAssessment2 = new Assessment();
    existingAssessment2.setId(2L);
    existingAssessment2.setModule(module);
    existingAssessment2.setWeight(80.0);

    Assessment updatedAssessment = new Assessment();
    updatedAssessment.setId(1L);
    updatedAssessment.setModule(module);
    updatedAssessment.setWeight(50.0); // Combined weight will exceed 100

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(existingAssessment1));
    when(assessmentRepository.findByModule(module))
        .thenReturn(List.of(existingAssessment1, existingAssessment2));

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.updateAssessment(3L, 1L, updatedAssessment);
    });

    assertEquals("Total weight of assessments cannot exceed 100%", exception.getMessage());
  }


  @Test
  public void testProfessorCanDeleteAssessment() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));

    assessmentService.deleteAssessment(1L, 1L);

    verify(assessmentRepository, times(1)).deleteById(1L);
  }

  @Test
  public void testNonProfessorCannotDeleteAssessment() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.deleteAssessment(2L, 1L);
    });

    verify(assessmentRepository, never()).deleteById(anyLong());
  }

  @Test
  public void testProfessorCannotDeleteNonExistentAssessment() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.deleteAssessment(1L, 1L);
    });

    verify(assessmentRepository, never()).deleteById(anyLong());
  }

  @Test
  public void testProfessorCanGetAssessmentStatistics() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    List<StudentAssessment> studentAssessments = Arrays.asList(new StudentAssessment() {
      {
        setScore(75.0f);
        setRegistration(new Registration() {
          {
            setStudent(new Account() {
              {
                setId(1L);
              }
            });
          }
        });
      }
    }, new StudentAssessment() {
      {
        setScore(90.0f);
        setRegistration(new Registration() {
          {
            setStudent(new Account() {
              {
                setId(2L);
              }
            });
          }
        });
      }
    }, new StudentAssessment() {
      {
        setScore(80.0f);
        setRegistration(new Registration() {
          {
            setStudent(new Account() {
              {
                setId(3L);
              }
            });
          }
        });
      }
    });
    assessment.setStudentAssessments(studentAssessments);
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));

    HashMap<String, Double> stats = assessmentService.getAssessmentStatistics(1L, 1L);

    assertNotNull(stats);
    assertEquals(75.0, stats.get("min"), 0.01);
    assertEquals(90.0, stats.get("max"), 0.01);
    assertEquals(81.67, stats.get("average"), 0.01);

    verify(assessmentRepository, times(1)).findById(1L);
  }

  @Test
  public void testNonProfessorCannotGetAssessmentStatistics() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.getAssessmentStatistics(2L, 1L);
    });

    verify(assessmentRepository, never()).findById(anyLong());
  }

  @Test
  public void testGetAssessmentStatisticsAssessmentNotFound() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.getAssessmentStatistics(1L, 1L);
    });

    assertEquals("Assessment not found.", exception.getMessage());
  }

  @Test
  public void testGetAssessmentStatisticsNoStudentAssessments() {
    Assessment assessment = new Assessment();
    assessment.setId(1L);
    assessment.setStudentAssessments(new ArrayList<>()); // Ensure an empty list is returned

    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      assessmentService.getAssessmentStatistics(1L, 1L);
    });

    assertEquals("No student assessments found for this assessment.", exception.getMessage());
  }


  @Test
  public void testProfessorCanGetAssessmentsForModule() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(assessmentRepository.findByModule(module)).thenReturn(List.of(assessment));

    List<Assessment> assessments = assessmentService.getAssessmentsForModule(1L, module);

    assertNotNull(assessments);
    assertEquals(1, assessments.size());
    assertEquals(20.0, assessments.get(0).getWeight());
    verify(assessmentRepository, times(1)).findByModule(module);
  }


}
