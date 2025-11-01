package uk.ac.ucl.comp0010.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;

/**
 * Unit tests for the Account class.
 */
public class AccountTest {

  @Test
  public void testGettersAndSetters() {
    Account account = new Account();

    // Set values
    account.setId(1L);
    account.setAccountType(AccountType.PROFESSOR);
    account.setFirstName("Gughan");
    account.setLastName("Ramakrishnan");
    account.setUserName("gughan.rmk");
    account.setEmail("gughan@gmail.com");

    // Assert values
    assertEquals(1L, account.getId());
    assertEquals(AccountType.PROFESSOR, account.getAccountType());
    assertEquals("Gughan", account.getFirstName());
    assertEquals("Ramakrishnan", account.getLastName());
    assertEquals("gughan.rmk", account.getUserName());
    assertEquals("gughan@gmail.com", account.getEmail());
  }

  @Test
  void testSetEmail_ValidEmail_Success() {

    Account account = new Account();

    String validEmail = "test@example.com";
    account.setEmail(validEmail);

    assertEquals(validEmail, account.getEmail(), "Email should be set correctly");
  }

  @Test
  void testSetEmail_InvalidEmail_ThrowsException() {

    Account account = new Account();

    String invalidEmail = "invalid-email";

    Exception exception = assertThrows(InvalidDataException.class, () ->
        account.setEmail(invalidEmail));

    assertEquals("Invalid email format: " + invalidEmail, exception.getMessage());
  }

  @Test
  void testSetEmail_NullEmail_ThrowsException() {

    Account account = new Account();

    Exception exception = assertThrows(InvalidDataException.class, () ->
        account.setEmail(null));

    assertEquals("Invalid email format: null", exception.getMessage());
  }

  @Test
  void testSetEmail_EmptyEmail_ThrowsException() {

    Account account = new Account();

    String emptyEmail = "";

    Exception exception = assertThrows(InvalidDataException.class, () ->
        account.setEmail(emptyEmail));

    assertEquals("Invalid email format: ", exception.getMessage());
  }

  @Test
  public void testAccountType() {
    Account account = new Account();
    // Set invalid account type
    account.setAccountType(AccountType.STUDENT);
    assertEquals(AccountType.STUDENT, account.getAccountType());
    account.setAccountType(AccountType.PROFESSOR);
    assertEquals(AccountType.PROFESSOR, account.getAccountType());
    account.setAccountType(AccountType.ADMIN);
    assertEquals(AccountType.ADMIN, account.getAccountType());
  }

  @Test
  public void testInvalidAccountType() {
    Account account = new Account();
    assertThrows(IllegalArgumentException.class, () -> {
      account.setAccountType(AccountType.valueOf("InvalidType"));
    });
  }

  @Test
  public void testEmptyAccountType() {
    Account account = new Account();
    assertThrows(InvalidDataException.class, () -> {
      account.setAccountType(null);
    });
  }

  @Test
  public void testFullName() {
    Account account = new Account();
    // Set first name and last name
    account.setFirstName("Alice");
    account.setLastName("Smith");
    // Verify full name
    assertEquals("Alice Smith", account.getFullName());
  }

  @Test
  public void testStudentRegistrationsRelationship() {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    Registration registration1 = new Registration();
    registration1.setId(101L);
    Registration registration2 = new Registration();
    registration2.setId(102L);
    account.setRegistrations(List.of(registration1, registration2));
    assertEquals(2, account.getRegistrations().size());
    assertEquals(101L, account.getRegistrations().get(0).getId());
    assertEquals(102L, account.getRegistrations().get(1).getId());
  }

  @Test
  public void testProfessorModulesRelationship() {
    Account professor = new Account();
    professor.setAccountType(AccountType.PROFESSOR);
    professor.setId(2L);
    professor.setFirstName("James");
    professor.setLastName("Bond");
    Module module1 = new Module();
    module1.setCode("COMP001");
    module1.setName("Logic");
    module1.setModuleLead(professor); // Set the professor as the module lead
    Module module2 = new Module();
    module2.setCode("COMP002");
    module2.setName("Data Structures");
    module2.setModuleLead(professor); // Set the professor as the module lead
    professor.setModules(List.of(module1, module2));
    assertEquals(2, professor.getModules().size());
    assertEquals("COMP001", professor.getModules().get(0).getCode());
    assertEquals("COMP002", professor.getModules().get(1).getCode());
    assertEquals(professor, professor.getModules().get(0).getModuleLead());
    assertEquals(professor, professor.getModules().get(1).getModuleLead());
  }
}
