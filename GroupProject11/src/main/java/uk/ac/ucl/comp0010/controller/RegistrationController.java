package uk.ac.ucl.comp0010.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.AccountDto;
import uk.ac.ucl.comp0010.dto.RegistrationDto;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.service.RegistrationService;

/**
 * RegistrationController to handle registration requests.
 */
@RestController
@RequestMapping("/registration")
public class RegistrationController {

  private final RegistrationService registrationService;

  /**
   * Constructor for RegistrationController.
   *
   * @param registrationService RegistrationService to handle registration requests.
   */
  public RegistrationController(RegistrationService registrationService) {
    this.registrationService = registrationService;
  }

  /**
   * Adding a registration for a student to a module.
   *
   * @param studentId the account id of the student
   * @param moduleCode the code to a specific module
   * @param adminId the account id of the admin adding the registration
   * @return the id of the registration
   */
  @PostMapping("/add")
  public ResponseEntity<String> addRegistration(
      @RequestParam Long studentId,
      @RequestParam String moduleCode,
      @RequestParam Long adminId
  ) {
    long registrationId = registrationService.registerStudentToModule(studentId, moduleCode,
        adminId);
    return ResponseEntity.ok(String.valueOf(registrationId));
  }

  /**
   * Deleting a registration for a student to a module.
   *
   * @param registrationId the id of the registration
   * @param adminId the account id of the admin deleting the registration
   * @return a response entity
   */
  @DeleteMapping("/delete")
  public ResponseEntity<String> deleteRegistration(
      @RequestParam Long registrationId,
      @RequestParam Long adminId
  ) {
    registrationService.deleteRegistration(registrationId, adminId);
    return ResponseEntity.ok().build();
  }

  /**
   * Get the list of students registered to a module.
   *
   * @param moduleCode the code to a specific module
   * @param accountId the account id of the admin/professor getting the list of students
   * @return a list of students registered to the module
   */
  @GetMapping("/module")
  public ResponseEntity<List<AccountDto>> getModule(
      @RequestParam String moduleCode,
      @RequestParam Long accountId
  ) {
    List<Account> students = registrationService.getStudentsForModule(moduleCode, accountId);
    List<AccountDto> studentsDto = students.stream().map(AccountDto::new).toList();
    return ResponseEntity.ok().body(studentsDto);
  }

  /**
   * Get the list of modules a student is registered to.
   *
   * @param studentId the account id of the student
   * @param adminId the account id of the admin getting the list of modules
   * @return a list of modules the student is registered to
   */
  @GetMapping("/student")
  public ResponseEntity<List<RegistrationDto>> getStudent(
      @RequestParam Long studentId,
      @RequestParam Long adminId
  ) {
    List<Registration> registrations = registrationService.getRegistrationsForStudent(studentId,
        adminId);
    List<RegistrationDto> registrationsDto = registrations.stream().map(RegistrationDto::new)
        .toList();
    return ResponseEntity.ok().body(registrationsDto);
  }
}
