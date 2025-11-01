package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.AccountRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccountServiceTest {

  @Mock
  private AccountRepository accountRepository;

  @InjectMocks
  private AccountService accountService;

  private Account adminAccount;
  private Account admin2Account;
  private Account studentAccount;
  private Account professorAccount;

  @BeforeEach
  void setUp() {
    adminAccount = new Account();
    adminAccount.setId(1L);
    adminAccount.setAccountType(AccountType.ADMIN);
    adminAccount.setUserName("admin");
    adminAccount.setPassword("password123");

    studentAccount = new Account();
    studentAccount.setId(2L);
    studentAccount.setAccountType(AccountType.STUDENT);
    studentAccount.setUserName("student");
    studentAccount.setPassword("password123");

    professorAccount = new Account();
    professorAccount.setId(3L);
    professorAccount.setAccountType(AccountType.PROFESSOR);
    professorAccount.setUserName("professor");
    professorAccount.setPassword("password123");

    admin2Account = new Account();
    admin2Account.setId(4L);
    admin2Account.setAccountType(AccountType.ADMIN);
    admin2Account.setUserName("admin2");
    admin2Account.setPassword("password123");
  }

  @Test
  void testCreateAccount_Success() {
    Account newAccount = new Account();
    newAccount.setUserName("newuser");
    newAccount.setPassword("password123");

    when(accountRepository.save(any(Account.class))).thenReturn(newAccount);

    Account createdAccount = accountService.createAccount(newAccount);

    assertEquals(AccountType.STUDENT, createdAccount.getAccountType());
    verify(accountRepository, times(1)).save(newAccount);
  }

  @Test
  void testCreateAccount_MissingUsername_ThrowsException() {
    Account invalidAccount = new Account();
    invalidAccount.setPassword("password123");

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.createAccount(invalidAccount));

    assertEquals("Username and Password are required to create an account.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testCreateAccount_MissingPassword_ThrowsException() {
    Account invalidAccount = new Account();
    invalidAccount.setUserName("newuser");

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.createAccount(invalidAccount));

    assertEquals("Username and Password are required to create an account.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testCreateAccount_NullPassword_ThrowsException() {
    Account invalidAccount = new Account();
    invalidAccount.setUserName("newuser");
    invalidAccount.setPassword(null);

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.createAccount(invalidAccount));

    assertEquals("Username and Password are required to create an account.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testCreateAccount_EmptyPassword_ThrowsException() {
    Account invalidAccount = new Account();
    invalidAccount.setUserName("newuser");
    invalidAccount.setPassword("");

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.createAccount(invalidAccount));

    assertEquals("Username and Password are required to create an account.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testCreateAccount_MissingUsernameAndPassword_ThrowsException() {
    Account invalidAccount = new Account();

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.createAccount(invalidAccount));

    assertEquals("Username and Password are required to create an account.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testCreateAccount_EmptyUsernameAndPassword_ThrowsException() {
    Account invalidAccount = new Account();
    invalidAccount.setUserName("");
    invalidAccount.setPassword("");

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.createAccount(invalidAccount));

    assertEquals("Username and Password are required to create an account.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testCreateAccount_AccountTypeIsSetToStudent() {
    Account newAccount = new Account();
    newAccount.setUserName("newuser");
    newAccount.setPassword("password123");

    when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
      Account savedAccount = invocation.getArgument(0);
      assertEquals(AccountType.STUDENT, savedAccount.getAccountType());
      return savedAccount;
    });

    Account createdAccount = accountService.createAccount(newAccount);
    assertEquals(AccountType.STUDENT, createdAccount.getAccountType());
    verify(accountRepository, times(1)).save(newAccount);
  }

  @Test
  void testUpdateAccountType_AsAdminWithValidID_Success() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount)); // Admin auth

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount)); // Target account fetch

    when(accountRepository.save(any(Account.class))).thenReturn(studentAccount);

    Account updatedAccount = accountService.updateAccountType(studentAccount, AccountType.ADMIN, 1L);

    assertEquals(AccountType.ADMIN, updatedAccount.getAccountType());
    verify(accountRepository, times(1)).save(studentAccount);
  }

  @Test
  void testUpdateAdminAccountType_AsAdminWithValidID_Success(){
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount)); // Admin auth

    when(accountRepository.findById(4L)).thenReturn(Optional.of(admin2Account)); // Target account fetch

    when(accountRepository.save(any(Account.class))).thenReturn(admin2Account);

    Account updatedAccount = accountService.updateAccountType(admin2Account, AccountType.STUDENT, 1L);

    assertEquals(AccountType.STUDENT, updatedAccount.getAccountType());
    verify(accountRepository, times(1)).save(admin2Account);

  }

  @Test
  void testUpdateProfessorAccountType_AsAdminWithValidID_Success() {
    // Set up the admin account for authentication
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount)); // Admin auth

    // Set up the target account as a professor with assigned modules
    professorAccount.setAccountType(AccountType.PROFESSOR);
    List<Module> modules = new ArrayList<>();
    modules.add(new Module());
    modules.add(new Module());
    professorAccount.setModules(modules);

    when(accountRepository.findById(3L)).thenReturn(Optional.of(professorAccount)); // Target account fetch

    when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
      Account savedAccount = invocation.getArgument(0);
      assertNull(savedAccount.getModules(), "Modules should be null for professor accounts");
      return savedAccount;
    });

    // Act - Update the account type of the professor account
    Account updatedAccount = accountService.updateAccountType(professorAccount, AccountType.ADMIN, 1L);

    // Assert - Verify that the account type is set to ADMIN, and modules are cleared
    assertEquals(AccountType.ADMIN, updatedAccount.getAccountType());
    assertNull(updatedAccount.getModules(), "Modules should be null after updating a professor account");
    verify(accountRepository, times(1)).save(professorAccount);
  }

  @Test
  void testUpdateAccountType_ToSameAccountType_ThrowsException() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount)); // Admin auth

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount)); // Target account fetch

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.updateAccountType(studentAccount, AccountType.STUDENT, 1L));

    assertEquals("Account type is already STUDENT.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class)); // Ensure no save is attempted
  }

  @Test
  void testUpdateAccountType_AsNonAdmin_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount)); // Non-admin auth

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.updateAccountType(studentAccount, AccountType.ADMIN, 2L));

    assertEquals("Only admins can update account types.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class)); // Ensure no save is attempted
  }

  @Test
  void testUpdateAccountType_AdminNotFound_ThrowsException() {

    when(accountRepository.findById(3L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.updateAccountType(studentAccount, AccountType.ADMIN, 3L));

    assertEquals("Only admins can update account types.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testUpdateAccountDetails_WithValidAccount_Success() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Account updatedDetails = new Account();
    updatedDetails.setUserName("updateduser");
    updatedDetails.setPassword("newpassword");
    updatedDetails.setId(2L);
    studentAccount.setUserName("updateuser");
    studentAccount.setPassword("password");
    when(accountRepository.save(any(Account.class))).thenReturn(studentAccount);

    Account updatedAccount = accountService.updateAccountDetails(updatedDetails,
        "updateuser", "password");

    assertEquals("updateduser", updatedAccount.getUserName());
    assertEquals("newpassword", updatedAccount.getPassword());
    verify(accountRepository, times(1)).save(studentAccount);
  }

  @Test
  void testUpdateAccountDetails_InvalidUsername_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Account updatedDetails = new Account();
    updatedDetails.setUserName("updateduser");
    updatedDetails.setPassword("newpassword");
    updatedDetails.setId(2L);

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.updateAccountDetails(updatedDetails, "wronguser", "password123"));

    assertEquals("Invalid username or password.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testUpdateAccountDetails_InvalidPassword_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Account updatedDetails = new Account();
    updatedDetails.setUserName("updateduser");
    updatedDetails.setPassword("newpassword");
    updatedDetails.setId(2L);

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.updateAccountDetails(updatedDetails, "student", "wrongpassword"));

    assertEquals("Invalid username or password.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testUpdateAccountDetails_InvalidUsernameAndPassword_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Account updatedDetails = new Account();
    updatedDetails.setUserName("updateduser");
    updatedDetails.setPassword("newpassword");
    updatedDetails.setId(2L);

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.updateAccountDetails(updatedDetails, "wronguser", "wrongpassword"));

    assertEquals("Invalid username or password.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testUpdateAccountDetails_AccountNotFound_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.empty());

    Account updatedDetails = new Account();
    updatedDetails.setId(2L);
    updatedDetails.setUserName("updateduser");

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.updateAccountDetails(updatedDetails, "updateduser",
            "password123"));

    assertEquals("Account not found.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testUpdateAccountType_TargetAccountNotFound_ThrowsException() {
    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));
    when(accountRepository.findById(2L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.updateAccountType(studentAccount, AccountType.ADMIN, 1L));

    assertEquals("Account not found.", exception.getMessage());
    verify(accountRepository, never()).save(any(Account.class));
  }

  @Test
  void testDeleteAccount_WithValidAccount_Success() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    accountService.deleteAccount(
        studentAccount, studentAccount.getUserName(), studentAccount.getPassword());

    verify(accountRepository, times(1)).delete(studentAccount);
  }

  @Test
  void testDeleteAccount_NonexistentAccount_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(InvalidDataException.class, () ->
        accountService.deleteAccount(studentAccount, studentAccount.getUserName(),
            studentAccount.getPassword()));

    assertEquals("Account not found.", exception.getMessage());

    verify(accountRepository, never()).delete(any(Account.class));
  }

  @Test
  void testGetAllAccounts_AsAdminWithValidID_Success() {

    when(accountRepository.findById(1L)).thenReturn(Optional.of(adminAccount));

    List<Account> accounts = new ArrayList<>();
    accounts.add(adminAccount);
    accounts.add(studentAccount);
    when(accountRepository.findAll()).thenReturn(accounts);

    List<Account> allAccounts = accountService.getAllAccounts(1L);

    assertEquals(2, allAccounts.size());
    verify(accountRepository, times(1)).findAll();
  }

  @Test
  void testGetAllAccounts_AsNonAdmin_ThrowsException() {

    when(accountRepository.findById(2L)).thenReturn(Optional.of(studentAccount));

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.getAllAccounts(2L));

    assertEquals("Only admins can view all accounts.", exception.getMessage());
    verify(accountRepository, never()).findAll();
  }

  @Test
  void testGetAllAccounts_AdminNotFound_ThrowsException() {

    when(accountRepository.findById(3L)).thenReturn(Optional.empty());

    Exception exception = assertThrows(UnauthorisedAccessException.class, () ->
        accountService.getAllAccounts(3L));

    assertEquals("Only admins can view all accounts.", exception.getMessage());
    verify(accountRepository, never()).findAll();
  }

  @Test
  void testGetAccountByUsernameAndPassword_WithValidCredentials_Success() {
    when(accountRepository.findByUserNameAndPassword("student", "password123")).thenReturn(
        studentAccount);

    Account account = accountService.getAccountByUsernameAndPassword("student", "password123");

    assertEquals(studentAccount, account);
  }

  @Test
  void testGetAccountByUsernameAndPassword_WithInvalidCredentials_ReturnsNull() {
    when(accountRepository.findByUserNameAndPassword("student", "wrongpassword")).thenReturn(null);

    Account account = accountService.getAccountByUsernameAndPassword("student", "wrongpassword");

    assertNull(account);
  }

  @Test
  void updateAccountDetails_successfullyUpdatesAccount() {
    // Arrange
    Account updatedDetails = new Account();
    updatedDetails.setId(1L);
    updatedDetails.setEmail("newEmail@example.com");
    updatedDetails.setFirstName("NewFirstName");
    updatedDetails.setLastName("NewLastName");
    updatedDetails.setUserName("newUsername");
    updatedDetails.setPassword("newPassword");

    Account existingAccount = new Account();
    existingAccount.setId(1L);
    existingAccount.setEmail("oldEmail@example.com");
    existingAccount.setFirstName("OldFirstName");
    existingAccount.setLastName("OldLastName");
    existingAccount.setUserName("correctUsername");
    existingAccount.setPassword("correctPassword");

    when(accountRepository.findById(anyLong())).thenReturn(Optional.of(existingAccount));
    when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    Account result = accountService.updateAccountDetails(updatedDetails, "correctUsername", "correctPassword");

    // Assert
    assertEquals("newEmail@example.com", result.getEmail());
    assertEquals("NewFirstName", result.getFirstName());
    assertEquals("NewLastName", result.getLastName());
    assertEquals("newUsername", result.getUserName());
    assertEquals("newPassword", result.getPassword());
    verify(accountRepository).save(result);
  }

  @Test
  void updateAccountDetails_nullOrEmptyFieldsAreNotUpdated() {
    // Arrange
    Account updatedDetails = new Account();
    updatedDetails.setId(1L);
    updatedDetails.setFirstName(""); // Should not update
    updatedDetails.setLastName("");
    updatedDetails.setUserName(""); // Should not update
    updatedDetails.setPassword("");
    Account existingAccount = new Account();
    existingAccount.setId(1L);
    existingAccount.setEmail("oldEmail@example.com");
    existingAccount.setFirstName("OldFirstName");
    existingAccount.setLastName("OldLastName");
    existingAccount.setUserName("correctUsername");
    existingAccount.setPassword("correctPassword");

    when(accountRepository.findById(anyLong())).thenReturn(Optional.of(existingAccount));
    when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
    // Act
    Account result = accountService.updateAccountDetails(updatedDetails, "correctUsername", "correctPassword");

    // Assert
    assertEquals("oldEmail@example.com", result.getEmail()); // Should remain unchanged
    assertEquals("OldFirstName", result.getFirstName()); // Should remain unchanged
    assertEquals("OldLastName", result.getLastName()); // Should be updated
    assertEquals("correctUsername", result.getUserName()); // Should remain unchanged
    assertEquals("correctPassword", result.getPassword()); // Should remain unchanged
    verify(accountRepository).save(result);
  }

  @Test
  void updateAccountDetails_noFieldsProvided_doesNotChangeAccount() {
    // Arrange
    Account updatedDetails = new Account();
    updatedDetails.setId(1L); // No other fields are provided
    Account existingAccount = new Account();
    existingAccount.setId(1L);
    existingAccount.setEmail("oldEmail@example.com");
    existingAccount.setFirstName("OldFirstName");
    existingAccount.setLastName("OldLastName");
    existingAccount.setUserName("correctUsername");
    existingAccount.setPassword("correctPassword");

    when(accountRepository.findById(anyLong())).thenReturn(Optional.of(existingAccount));
    when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    Account result = accountService.updateAccountDetails(updatedDetails, "correctUsername", "correctPassword");

    // Assert
    assertEquals("oldEmail@example.com", result.getEmail());
    assertEquals("OldFirstName", result.getFirstName());
    assertEquals("OldLastName", result.getLastName());
    assertEquals("correctUsername", result.getUserName());
    assertEquals("correctPassword", result.getPassword());
    verify(accountRepository).save(result);
  }

  @Test
  void deleteAccount_invalidUsernameOrPassword_throwsOnlyAccountOwnerException() {
    // Arrange
    Account account = new Account();
    account.setId(1L);
    Account existingAccount = new Account();
    existingAccount.setId(1L);
    existingAccount.setUserName("correctUsername");
    existingAccount.setPassword("correctPassword");

    when(accountRepository.findById(anyLong())).thenReturn(Optional.of(existingAccount));

    // Act & Assert
    assertThrows(UnauthorisedAccessException.class, () ->
        accountService.deleteAccount(account, "wrongUsername", "correctPassword")
    );

    assertThrows(UnauthorisedAccessException.class, () ->
        accountService.deleteAccount(account, "correctUsername", "wrongPassword")
    );

    assertThrows(UnauthorisedAccessException.class, () ->
        accountService.deleteAccount(account, "wrongUsername", "wrongPassword")
    );
  }
}
