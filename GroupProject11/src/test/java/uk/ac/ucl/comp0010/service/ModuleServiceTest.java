package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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
 * Unit tests for the ModuleService class, with accountId-based permissions.
 */
public class ModuleServiceTest {

  @Mock
  private ModuleRepository moduleRepository;

  @Mock
  private AccountRepository accountRepository;

  @Mock
  private AssessmentRepository assessmentRepository;

  @Mock
  private CourseRepository courseRepository;

  @Mock
  private RegistrationRepository registrationRepository;

  @Mock
  private StudentAssessmentRepository studentAssessmentRepository;
  
  @InjectMocks
  private ModuleService moduleService;

  private Account adminAccount;
  private Account studentAccount;
  private Account professorAccount;
  private Module module;
  private Course course;

  @BeforeEach
  public void setUp() {
    MockitoAnnotations.openMocks(this);

    adminAccount = new Account();
    adminAccount.setId(1L);
    adminAccount.setAccountType(AccountType.ADMIN);

    studentAccount = new Account();
    studentAccount.setId(2L);
    studentAccount.setAccountType(AccountType.STUDENT);

    professorAccount = new Account();
    professorAccount.setId(3L);
    professorAccount.setAccountType(AccountType.PROFESSOR);

    course = new Course();
    course.setCourseName("Computer Science");

    module = new Module();
    module.setCode("CS101");
    module.setName("Introduction to Computer Science");
    module.setMnc(false);
    module.setModuleLead(professorAccount);
    module.setCourseName(course);
  }

  @Test
  public void testAdminCanCreateModule() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.save(module)).thenReturn(module);

    Module createdModule = moduleService.createModule(1L, module);

    assertNotNull(createdModule);
    assertEquals("CS101", createdModule.getCode());
    verify(moduleRepository, times(1)).save(module);
  }

  @Test
  public void testNonAdminCannotCreateModule() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.createModule(2L, module);
    });

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.createModule(3L, module);
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }

  @Test
  public void testCannotCreateModuleWithExistingCode() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));

    Module newmodule = new Module();
    newmodule.setCode("CS101");
    newmodule.setCourseName(course);

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.createModule(1L, newmodule);
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }

  @Test
  public void testCannotCreateModuleWithNullCourse() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));

    Module newmodule = new Module();
    newmodule.setCode("CS101");
    newmodule.setCourseName(null);

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.createModule(1L, newmodule);
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }

  @Test
  public void testCannotCreateModuleWithEmptyCourse(){
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));

    course = new Course();
    course.setCourseName("");

    Module newmodule = new Module();
    newmodule.setCode("CS101");
    newmodule.setCourseName(course);

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.createModule(1L, newmodule);
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }


  @Test
  public void testAdminCanUpdateModule() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));
    when(moduleRepository.save(module)).thenReturn(module);
    when(courseRepository.findById(anyString())).thenReturn(Optional.of(new Course()));
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));

    Module updatedModule = moduleService.updateModule(1L, "CS101", module, 3L, "CS");

    assertNotNull(updatedModule);
    assertEquals("CS101", updatedModule.getCode());
    verify(moduleRepository, times(1)).save(module);
  }

  @Test
  public void testNonAdminCannotUpdateModule() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.updateModule(2L, "CS101", module, 3L, "CS");
    });

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.updateModule(3L, "CS101", module, 3L, "CS");
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }

  @Test
  public void testUpdateModuleNotFound() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.updateModule(1L, "CS101", module, 3L, "CS");
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }

  @Test
  public void testFailUpdateModuleNonExistentCourse() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));
    when(courseRepository.findById(anyString())).thenReturn(Optional.empty());
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.updateModule(1L, "CS101", module, 3L, "CS");
    });

    verify(moduleRepository, never()).save(any(Module.class));
  }

  @Test
  public void testSuccessUpdateModuleNonExistentModuleLead() {
    course = new Course();
    course.setCourseName("Computer Science");
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));
    when(courseRepository.findById(anyString())).thenReturn(Optional.of(course));
    when(accountRepository.findById(3L)).thenReturn(Optional.empty());

    Module updatedModule = moduleService.updateModule(1L, "CS101", module, null, "CS");

    verify(moduleRepository, times(1)).save(module);
  }

  @Test
  public void testAdminCanDeleteModule() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));

    moduleService.deleteModule(1L, "CS101");

    verify(moduleRepository, times(1)).delete(module);
  }

  @Test
  public void testNonAdminCannotDeleteModule() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.deleteModule(2L, "CS101");
    });

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.deleteModule(3L, "CS101");
    });

    verify(moduleRepository, never()).deleteByCode(anyString());
  }

  @Test
  public void testDeleteModuleNotFound() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.deleteModule(1L, "CS101");
    });

    verify(moduleRepository, never()).deleteByCode("CS101");
  }

  @Test
  public void testAdminCanGetAllModules() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    List<Module> moduleList = Arrays.asList(module);
    when(moduleRepository.findAll()).thenReturn(moduleList);

    List<Module> result = moduleService.getAllModules(1L);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("CS101", result.get(0).getCode());
  }

  @Test
  public void testAdminIdNonExistent() {
    when(accountRepository.findById(4L)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getAllModules(4L);
    });

    verify(moduleRepository, never()).findAll();
  }


  @Test
  public void testNonAdminCannotGetAllModules() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getAllModules(2L);
    });

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getAllModules(3L);
    });

    verify(moduleRepository, never()).findAll();
  }

  @Test
  public void testStudentCanGetEnrolledModules() {
    Registration registration = new Registration();
    registration.setModule(module);
    registration.setStudent(studentAccount);

    studentAccount.setRegistrations(Arrays.asList(registration));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));
    when(moduleRepository.findByCourseName(any(Course.class))).thenReturn(Arrays.asList(module));

    List<Module> result = moduleService.getEnrolledModules(2L);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("CS101", result.get(0).getCode());
  }

  @Test
  public void testStudentNotFoundGetEnrolledModules() {
    when(accountRepository.findById(4L)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getEnrolledModules(4L);
    });

    verify(moduleRepository, never()).findByCourseName(any(Course.class));
  }

  @Test
  public void testNonStudentGetEnrolledModules() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getEnrolledModules(1L);
    });

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getEnrolledModules(3L);
    });

    verify(moduleRepository, never()).findByCourseName(any(Course.class));
  }

  @Test
  public void testProfessorCanGetModuleStatistics() {
    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount));
    when(moduleRepository.findByModuleLead(professorAccount)).thenReturn(Arrays.asList(module));

    List<Module> result = moduleService.getModulesForProfessor(3L);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("CS101", result.get(0).getCode());
  }

  @Test
  public void testProfessorNotFoundGetModuleStatistics() {
    when(accountRepository.findById(4L)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModulesForProfessor(4L);
    });

    verify(moduleRepository, never()).findByModuleLead(any(Account.class));
  }

  @Test
  public void testNonProfessorGetModuleStatistics() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getModulesForProfessor(1L);
    });

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));
    assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getModulesForProfessor(2L);
    });

    verify(moduleRepository, never()).findByModuleLead(any(Account.class));
  }

  @Test
  void testGetStudentMark() {
    Long accountId = 1L;
    String moduleCode = "COMP0010";
    double expectedMark = 85.0; // This is the expected result calculated manually.
    Account student = new Account();
    student.setId(accountId);
    Module module = new Module();
    module.setCode(moduleCode);
    Assessment assessment1 = new Assessment();
    assessment1.setWeight(50.0);
    Assessment assessment2 = new Assessment();
    assessment2.setWeight(50.0);
    List<Assessment> assessments = Arrays.asList(assessment1, assessment2);
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    StudentAssessment studentAssessment1 = new StudentAssessment();
    studentAssessment1.setScore(90.0f); // Max score for assessment1
    StudentAssessment studentAssessment2 = new StudentAssessment();
    studentAssessment2.setScore(80.0f); // Max score for assessment2
    when(accountRepository.findById(accountId)).thenReturn(Optional.of(student));
    when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));
    when(assessmentRepository.findByModule(module)).thenReturn(assessments);
    when(registrationRepository.findByStudentAndModule(student, module)).thenReturn(registration);
    when(studentAssessmentRepository.findAllByRegistrationAndAssessment(registration, assessment1))
        .thenReturn(Collections.singletonList(studentAssessment1));
    when(studentAssessmentRepository.findAllByRegistrationAndAssessment(registration, assessment2))
        .thenReturn(Collections.singletonList(studentAssessment2));
    Double actualMark = moduleService.getStudentMark(moduleCode, accountId);
    assertEquals(expectedMark, actualMark, 0.01); // Delta for floating-point comparison
  }

  @Test
  public void testFindByCode() {
    when(moduleRepository.findByCode("CS101")).thenReturn(Optional.of(module));
    Module result = moduleService.findByCode("CS101");
    assertNotNull(result);
    assertEquals("CS101", result.getCode());
  }
  @Test
  void testGetModuleStatistics_AccountNotFound_ThrowsException() {
    when(accountRepository.findById(1L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleStatistics(1L, "COMP0010");
    });

    assertEquals("Account not found.", exception.getMessage());
  }

  @Test
  void testGetModuleStatistics_NotProfessor_ThrowsException() {
    Account studentAccount = new Account();
    studentAccount.setId(1L);
    studentAccount.setAccountType(AccountType.STUDENT);

    when(accountRepository.findById(1L)).thenReturn(Optional.of(studentAccount));

    Exception exception = assertThrows(UnauthorisedAccessException.class, () -> {
      moduleService.getModuleStatistics(1L, "COMP0010");
    });

    assertEquals("Only professors can view module statistics.", exception.getMessage());
  }

  @Test
  void testGetModuleStatistics_ModuleNotFound_ThrowsException() {
    Account professorAccount = new Account();
    professorAccount.setId(1L);
    professorAccount.setAccountType(AccountType.PROFESSOR);

    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.empty());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleStatistics(1L, "COMP0010");
    });

    assertEquals("Module not found.", exception.getMessage());
  }

  @Test
  void testGetModuleStatistics_NoStudentsEnrolled_ThrowsException() {
    Account professorAccount = new Account();
    professorAccount.setId(1L);
    professorAccount.setAccountType(AccountType.PROFESSOR);

    Module module = new Module();
    module.setCode("COMP0010");

    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Collections.emptyList());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleStatistics(1L, "COMP0010");
    });

    assertEquals("No students enrolled in the module.", exception.getMessage());
  }

  @Test
  void testGetModuleStatistics_ValidScenario() {
    Account professorAccount = new Account();
    professorAccount.setId(1L);
    professorAccount.setAccountType(AccountType.PROFESSOR);

    Account studentAccount1 = new Account();
    studentAccount1.setId(101L);

    Account studentAccount2 = new Account();
    studentAccount2.setId(102L);

    Module module = new Module();
    module.setCode("COMP0010");

    Assessment assessment = new Assessment();
    assessment.setModule(module);
    assessment.setWeight(100.0); // Ensure the weight is set to avoid NullPointerException

    StudentAssessment studentAssessment1 = new StudentAssessment();
    studentAssessment1.setScore(75.0f); // Float score

    StudentAssessment studentAssessment2 = new StudentAssessment();
    studentAssessment2.setScore(85.0f); // Float score

    Registration registration1 = new Registration();
    registration1.setStudent(studentAccount1);
    registration1.setModule(module);

    Registration registration2 = new Registration();
    registration2.setStudent(studentAccount2);
    registration2.setModule(module);

    // Mocking repositories
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(accountRepository.findById(101L)).thenReturn(Optional.of(studentAccount1));
    when(accountRepository.findById(102L)).thenReturn(Optional.of(studentAccount2));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Arrays.asList(registration1, registration2));
    when(assessmentRepository.findByModule(module)).thenReturn(List.of(assessment));
    when(studentAssessmentRepository.findAllByRegistrationAndAssessment(registration1, assessment))
        .thenReturn(List.of(studentAssessment1));
    when(studentAssessmentRepository.findAllByRegistrationAndAssessment(registration2, assessment))
        .thenReturn(List.of(studentAssessment2));

    // Test method
    ModuleService.Statistics stats = moduleService.getModuleStatistics(1L, "COMP0010");

    // Assertions
    assertNotNull(stats);
    assertEquals(80.0, stats.getAverage(), 0.001f); // Float comparison
    assertEquals(75.0, stats.getMin(), 0.001f); // Float comparison
    assertEquals(85.0, stats.getMax(), 0.001f); // Float comparison
  }

  @Test
  public void testGetModuleLeadFromId_Success() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));

    Account result = moduleService.getModuleLeadFromId(1L);

    assertEquals(professorAccount, result);
  }

  @Test
  public void testGetModuleLeadFromId_AccountNotFound() {
    when(accountRepository.findById(3L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleLeadFromId(3L);
    });
  }

  @Test
  public void testGetModuleLeadFromId_NotProfessor() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleLeadFromId(2L);
    });
  }

  @Test
  public void testUpdateModule_NotProfessor() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.updateModule(1L, "COMP0010", new Module(), 2L, null);
    });
  }

  @Test
  public void testUpdateModuleProfessorNotFound(){
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(accountRepository.findById(2L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      moduleService.updateModule(1L, "COMP0010", new Module(), 10L, null);
    });
  }

  @Test
  void testGetModuleStatistics_NoAssessmentsFound() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Arrays.asList(new Registration()));
    when(assessmentRepository.findByModule(module)).thenReturn(Collections.emptyList());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleStatistics(1L, "COMP0010");
    });

    assertEquals("No assessments found for the module.", exception.getMessage());
  }

  @Test
  void testGetModuleStatistics_NoStudentsEnrolled() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Collections.emptyList());

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
      moduleService.getModuleStatistics(1L, "COMP0010");
    });

    assertEquals("No students enrolled in the module.", exception.getMessage());
  }

  @Test
  void testGetModuleStatistics_WeightIsZero(){
    Account professorAccount = new Account();
    professorAccount.setId(1L);
    professorAccount.setAccountType(AccountType.PROFESSOR);

    Account studentAccount1 = new Account();
    studentAccount1.setId(101L);

    Account studentAccount2 = new Account();
    studentAccount2.setId(102L);

    Module module = new Module();
    module.setCode("COMP0010");

    Assessment assessment = new Assessment();
    assessment.setModule(module);
    assessment.setWeight(0.0); // Ensure the weight is set to avoid NullPointerException

    StudentAssessment studentAssessment1 = new StudentAssessment();
    studentAssessment1.setScore(75.0f); // Float score

    StudentAssessment studentAssessment2 = new StudentAssessment();
    studentAssessment2.setScore(85.0f); // Float score

    Registration registration1 = new Registration();
    registration1.setStudent(studentAccount1);
    registration1.setModule(module);

    Registration registration2 = new Registration();
    registration2.setStudent(studentAccount2);
    registration2.setModule(module);

    // Mocking repositories
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professorAccount));
    when(accountRepository.findById(101L)).thenReturn(Optional.of(studentAccount1));
    when(accountRepository.findById(102L)).thenReturn(Optional.of(studentAccount2));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Arrays.asList(registration1, registration2));
    when(assessmentRepository.findByModule(module)).thenReturn(List.of(assessment));
    when(studentAssessmentRepository.findAllByRegistrationAndAssessment(registration1, assessment))
        .thenReturn(List.of(studentAssessment1));
    when(studentAssessmentRepository.findAllByRegistrationAndAssessment(registration2, assessment))
        .thenReturn(List.of(studentAssessment2));

    // Test method
    ModuleService.Statistics stats = moduleService.getModuleStatistics(1L, "COMP0010");

    // Assertions
    assertNotNull(stats);
    assertEquals(0.0, stats.getAverage(), 0.001f); // Float comparison
    assertEquals(0.0, stats.getMin(), 0.001f); // Float comparison
    assertEquals(0.0, stats.getMax(), 0.001f); // Float comparison
  }
}
