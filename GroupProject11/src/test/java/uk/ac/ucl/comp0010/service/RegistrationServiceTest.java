package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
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
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.RegistrationRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class RegistrationServiceTest {

  @Mock
  private RegistrationRepository registrationRepository;

  @Mock
  private AccountRepository accountRepository;

  @Mock
  private ModuleRepository moduleRepository;

  @InjectMocks
  private RegistrationService registrationService;

  private Account student;
  private Account admin;
  private Module module;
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
    professor.setId(1L);
    professor.setAccountType(AccountType.PROFESSOR);

    module = new Module();
    module.setCode("COMP0010");
    module.setModuleLead(professor);
  }

  @Test
  void testAdminsCanRegisterStudentToModule() {
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.save(any(Registration.class))).thenReturn(registration);

    Long regId = registrationService.registerStudentToModule(1L, "COMP0010", 2L);

    // Verify
    assertEquals(1L, regId);
  }

  @Test
  void testNonAdminsCannotRegisterStudentToModule() {
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(student));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.save(any(Registration.class))).thenReturn(registration);

    assertThrows(UnauthorisedAccessException.class,
        () -> registrationService.registerStudentToModule(1L, "COMP0010", 2L));
  }

  @Test
  void testEmptyAdminsCannotRegisterStudentToModule() {
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.empty());
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.save(any(Registration.class))).thenReturn(registration);

    assertThrows(UnauthorisedAccessException.class,
        () -> registrationService.registerStudentToModule(1L, "COMP0010", 2L));
  }

  @Test
  void testEmptyStudentCannotRegisterStudentToModule() {
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.empty());
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.save(any(Registration.class))).thenReturn(registration);

    assertThrows(IllegalArgumentException.class,
        () -> registrationService.registerStudentToModule(1L, "COMP0010", 2L));
  }

  //fail empty module
  @Test
  void testEmptyModuleCannotRegisterStudentToModule() {
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.empty());
    when(registrationRepository.save(any(Registration.class))).thenReturn(registration);

    assertThrows(IllegalArgumentException.class,
        () -> registrationService.registerStudentToModule(1L, "COMP0010", 2L));
  }

  @Test
  void testAdminsCanDeleteRegistration() {
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));

    registrationService.deleteRegistration(1L, 2L);

    // Verify that the delete method was called
    verify(registrationRepository).deleteById(1L);
  }

  @Test
  void testNonAdminsCannotDeleteRegistration() {
    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(student));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    
    // Verify that an exception was thrown
    assertThrows(UnauthorisedAccessException.class,
        () -> registrationService.deleteRegistration(1L, 2L));

    // Verify that the delete method was not called
    verify(registrationRepository, never()).deleteById(1L);
  }

  @Test
  void testProfessorsCanGetListOfStudents() {
    // Mock registration
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(moduleRepository.findByModuleLead(any(Account.class))).thenReturn(List.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(List.of(registration));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));

    List<Account> students = registrationService.getStudentsForModule("COMP0010", 2L);

    // Verify student returned
    assertEquals(1, students.size());
    assertEquals(student, students.get(0));
  }

  @Test
  void testNonProfessorsCannotGetListOfStudents() {
    // Mock registration
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(student));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(moduleRepository.findByModuleLead(any(Account.class))).thenReturn(List.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(List.of(registration));
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));

    // Verify error thrown
    assertThrows(UnauthorisedAccessException.class,
        () -> registrationService.getStudentsForModule("COMP0010", 2L));
  }

  @Test
  void testAdminsCanGetListOfRegistrationsForStudent() {
    // Mock registration
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(registrationRepository.findByStudent(student)).thenReturn(List.of(registration));

    List<Registration> registrations = registrationService.getRegistrationsForStudent(1L, 2L);

    // Verify student returned
    assertEquals(1, registrations.size());
    assertEquals(registration, registrations.get(0));
  }

  @Test
  void testNonAdminsCannotGetListOfRegistrationsForStudent() {
    // Mock registration
    Registration registration = new Registration();
    registration.setStudent(student);
    registration.setModule(module);
    registration.setId(1L);

    // Mocking behaviour
    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(student));
    when(registrationRepository.findByStudent(student)).thenReturn(List.of(registration));

    // Verify error thrown
    assertThrows(UnauthorisedAccessException.class,
        () -> registrationService.getRegistrationsForStudent(1L, 2L));
  }

  @Test
  void testRegisterStudentToModule_StudentAlreadyRegistered() {
    Registration existingRegistration = new Registration();
    existingRegistration.setStudent(student);
    existingRegistration.setModule(module);

    when(accountRepository.findById(1L)).thenReturn(Optional.of(student));
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByStudentAndModule(student, module)).thenReturn(existingRegistration);

    assertThrows(IllegalArgumentException.class, () -> {
      registrationService.registerStudentToModule(1L, "COMP0010", 2L);
    });
  }

  @Test
  void testGetStudentsForModule_Admin() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Collections.emptyList());

    List<Account> students = registrationService.getStudentsForModule("COMP0010", 2L);

    assertTrue(students.isEmpty());
  }

  @Test
  void testGetStudentsForModule_Professor() {
    Account professor = new Account();
    professor.setId(3L);
    professor.setAccountType(AccountType.PROFESSOR);
    module.setModuleLead(professor);

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professor));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));
    when(registrationRepository.findByModule(module)).thenReturn(Collections.emptyList());

    List<Account> students = registrationService.getStudentsForModule("COMP0010", 3L);

    assertTrue(students.isEmpty());
  }

  @Test
  void testGetStudentsForModule_ModuleNotFound() {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(admin));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
      registrationService.getStudentsForModule("COMP0010", 2L);
    });
  }

  @Test
  void testIsAdminWithAdminAccount() throws Exception {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(admin));

    Method method = RegistrationService.class.getDeclaredMethod("isAdmin", Long.class);
    method.setAccessible(true);
    boolean result = (boolean) method.invoke(registrationService, 1L);

    assertTrue(result);
  }

  @Test
  void testIsAdminWithNonAdminAccount() throws Exception {
    when(accountRepository.findById(2L)).thenReturn(Optional.of(student));

    Method method = RegistrationService.class.getDeclaredMethod("isAdmin", Long.class);
    method.setAccessible(true);
    boolean result = (boolean) method.invoke(registrationService, 2L);

    assertFalse(result);
  }

  @Test
  void testIsAdminWithNonExistentAccount() throws Exception {
    when(accountRepository.findById(3L)).thenReturn(Optional.empty());

    Method method = RegistrationService.class.getDeclaredMethod("isAdmin", Long.class);
    method.setAccessible(true);
    boolean result = (boolean) method.invoke(registrationService, 3L);

    assertFalse(result);
  }

  @Test
  void testCheckProfessorWithValidProfessor() throws Exception {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professor));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));

    Method method = RegistrationService.class.getDeclaredMethod("checkProfessor", Long.class,
        String.class);
    method.setAccessible(true);
    method.invoke(registrationService, 1L, "COMP0010");
  }

  @Test
  void testCheckProfessorWithNonProfessorAccount() throws Exception {
    Account student = new Account();
    student.setId(2L);
    student.setAccountType(AccountType.STUDENT);

    when(accountRepository.findById(2L)).thenReturn(Optional.of(student));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));

    Method method = RegistrationService.class.getDeclaredMethod("checkProfessor", Long.class,
        String.class);
    method.setAccessible(true);

    InvocationTargetException exception = assertThrows(InvocationTargetException.class,
        () -> method.invoke(registrationService, 2L, "COMP0010"));
    assertTrue(exception.getCause() instanceof UnauthorisedAccessException);
  }

  @Test
  void testCheckProfessorWithNonExistentAccount() throws Exception {
    when(accountRepository.findById(3L)).thenReturn(Optional.empty());
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));

    Method method = RegistrationService.class.getDeclaredMethod("checkProfessor", Long.class,
        String.class);
    method.setAccessible(true);

    InvocationTargetException exception = assertThrows(InvocationTargetException.class,
        () -> method.invoke(registrationService, 3L, "COMP0010"));
    assertTrue(exception.getCause() instanceof UnauthorisedAccessException);
  }

  @Test
  void testCheckProfessorWithNonExistentModule() throws Exception {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(professor));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.empty());

    Method method = RegistrationService.class.getDeclaredMethod("checkProfessor", Long.class,
        String.class);
    method.setAccessible(true);

    InvocationTargetException exception = assertThrows(InvocationTargetException.class,
        () -> method.invoke(registrationService, 1L, "COMP0010"));
    assertTrue(exception.getCause() instanceof UnauthorisedAccessException);
  }

  @Test
  void testCheckProfessorWithNonLeadProfessor() throws Exception {
    Account anotherProfessor = new Account();
    anotherProfessor.setId(2L);
    anotherProfessor.setAccountType(AccountType.PROFESSOR);

    when(accountRepository.findById(2L)).thenReturn(Optional.of(anotherProfessor));
    when(moduleRepository.findByCode("COMP0010")).thenReturn(Optional.of(module));

    Method method = RegistrationService.class.getDeclaredMethod("checkProfessor", Long.class,
        String.class);
    method.setAccessible(true);

    InvocationTargetException exception = assertThrows(InvocationTargetException.class,
        () -> method.invoke(registrationService, 2L, "COMP0010"));
    assertTrue(exception.getCause() instanceof UnauthorisedAccessException);
  }
}