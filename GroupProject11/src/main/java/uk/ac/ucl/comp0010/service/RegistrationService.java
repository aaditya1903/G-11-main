package uk.ac.ucl.comp0010.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.repository.AccountRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.RegistrationRepository;

/**
 * Service for student registrations.
 */
@Service
public class RegistrationService {
  @Autowired
  private RegistrationRepository registrationRepository;

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private ModuleRepository moduleRepository;

  private void checkAdmin(Long adminId) {
    Optional<Account> admin = accountRepository.findById(adminId);
    if (admin.isEmpty() || admin.get().getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins can perform this operation.");
    }
  }

  private boolean isAdmin(Long accountId) {
    Optional<Account> account = accountRepository.findById(accountId);
    return account.isPresent() && account.get().getAccountType() == AccountType.ADMIN;
  }

  private void checkProfessor(Long professorId, String moduleCode) {
    Optional<Account> professor = accountRepository.findById(professorId);
    Optional<Module> module = moduleRepository.findByCode(moduleCode);
    if (professor.isEmpty() || module.isEmpty()
        || professor.get().getAccountType() != AccountType.PROFESSOR) {
      throw new UnauthorisedAccessException("Only professors can perform this operation.");
    }

    if (!professorId.equals(module.get().getModuleLead().getId())) {
      throw new UnauthorisedAccessException("Professor is not the lead for this module.");
    }
  }

  /**
   * Registers a student to a module.
   *
   * @param studentId  The ID of the student to register.
   * @param moduleCode The code of the module to register the student to.
   * @param adminId    The ID of the admin performing the registration.
   * @return The ID of the registration.
   */
  public long registerStudentToModule(Long studentId, String moduleCode, Long adminId) {
    checkAdmin(adminId);
    Optional<Account> student = accountRepository.findById(studentId);
    Optional<Module> module = moduleRepository.findByCode(moduleCode);

    if (student.isEmpty() || module.isEmpty()) {
      throw new IllegalArgumentException("Invalid student or module.");
    }

    if (registrationRepository.findByStudentAndModule(student.get(), module.get()) != null) {
      throw new IllegalArgumentException("Student is already registered to this module.");
    }

    Registration registration = new Registration();
    registration.setStudent(student.get());
    registration.setModule(module.get());

    return registrationRepository.save(registration).getId();
  }

  /**
   * Deletes a registration.
   *
   * @param regId   The ID of the registration to delete.
   * @param adminId The ID of the admin performing the deletion.
   */
  public void deleteRegistration(long regId, long adminId) {
    checkAdmin(adminId);
    registrationRepository.deleteById(regId);
  }

  /**
   * Gets the students registered to a module.
   *
   * @param moduleCode The code of the module to get the students for.
   * @param accountId    The ID of the admin/professor performing the operation.
   * @return The students registered to the module.
   */
  public List<Account> getStudentsForModule(String moduleCode, long accountId) {
    if (isAdmin(accountId)) {
      checkAdmin(accountId);
    } else {
      checkProfessor(accountId, moduleCode);
    }

    Module module = moduleRepository.findByCode(moduleCode).orElseThrow(
        () -> new IllegalArgumentException("Module not found.")
    );

    ArrayList<Account> students = new ArrayList<>();
    for (Registration registration : registrationRepository.findByModule(module)) {
      students.add(registration.getStudent());
    }

    return students;
  }

  /**
   * Gets the registrations for a student.
   *
   * @param studentId The ID of the student to get the registrations for.
   * @param adminId   The ID of the admin performing the operation.
   * @return The registrations for the student.
   */
  public List<Registration> getRegistrationsForStudent(long studentId, long adminId) {
    checkAdmin(adminId);
    Account student = accountRepository.findById(studentId).orElseThrow();
    return registrationRepository.findByStudent(student);
  }
}

