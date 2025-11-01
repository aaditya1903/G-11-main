package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.enums.AccountType;

@DataJpaTest
public class AccountRepositoryTest {

  @Autowired
  private AccountRepository accountRepository;

  @AfterEach
  void tearDown() {
    accountRepository.deleteAll();
  }

  @BeforeEach
  void setUp() {
    accountRepository.deleteAll();
  }

  @Test
  public void testSaveAccount() {
    Account account = new Account();
    account.setFirstName("Dance");
    account.setLastName("Diaries");
    account.setUserName("dancediaries");
    account.setEmail("dance.diaries@example.com");
    account.setPassword("styles");
    account.setAccountType(AccountType.STUDENT);

    accountRepository.save(account);

    Optional<Account> retrievedAccount = accountRepository.findById(account.getId());
    assertTrue(retrievedAccount.isPresent());
    assertEquals("Dance", retrievedAccount.get().getFirstName());
    assertEquals("Diaries", retrievedAccount.get().getLastName());
    assertEquals("dancediaries", retrievedAccount.get().getUserName());
    assertEquals("dance.diaries@example.com", retrievedAccount.get().getEmail());
    assertEquals(AccountType.STUDENT, retrievedAccount.get().getAccountType());
  }

  @Test
  public void testFindById() {
    Account account = new Account();
    account.setFirstName("Jane");
    account.setLastName("Smith");
    account.setUserName("janesmith");
    account.setEmail("jane.smith@example.com");
    account.setPassword("anothersecurepassword");
    account.setAccountType(AccountType.ADMIN);

    accountRepository.save(account);

    Optional<Account> retrievedAccount = accountRepository.findById(account.getId());
    assertTrue(retrievedAccount.isPresent());
    assertEquals("Jane", retrievedAccount.get().getFirstName());
    assertEquals("Smith", retrievedAccount.get().getLastName());
    assertEquals(AccountType.ADMIN, retrievedAccount.get().getAccountType());
  }

  @Test
  public void testDeleteById() {
    Account account = new Account();
    account.setFirstName("Alice");
    account.setLastName("Johnson");
    account.setUserName("alicejohnson");
    account.setEmail("alice.johnson@example.com");
    account.setPassword("password123");
    account.setAccountType(AccountType.PROFESSOR);

    accountRepository.save(account);

    accountRepository.deleteById(account.getId());

    Optional<Account> deletedAccount = accountRepository.findById(account.getId());
    assertFalse(deletedAccount.isPresent());
  }

  @Test
  public void testExistsById() {
    Account account = new Account();
    account.setFirstName("Daisy");
    account.setLastName("Miller");
    account.setUserName("daisymiller");
    account.setEmail("daisy.miller@example.com");
    account.setPassword("securepassword123");
    account.setAccountType(AccountType.STUDENT);

    accountRepository.save(account);

    boolean exists = accountRepository.existsById(account.getId());
    assertTrue(exists);

    accountRepository.deleteById(account.getId());

    boolean stillExists = accountRepository.existsById(account.getId());
    assertFalse(stillExists);
  }

  @Test
  public void testFindByAccountType() {
    Account studentAccount = new Account();
    studentAccount.setFirstName("Alice");
    studentAccount.setLastName("Johnson");
    studentAccount.setUserName("alicejohnson");
    studentAccount.setEmail("alice.johnson@example.com");
    studentAccount.setPassword("password123");
    studentAccount.setAccountType(AccountType.STUDENT);

    Account adminAccount = new Account();
    adminAccount.setFirstName("Bob");
    adminAccount.setLastName("Smith");
    adminAccount.setUserName("bobsmith");
    adminAccount.setEmail("bob.smith@example.com");
    adminAccount.setPassword("adminpassword");
    adminAccount.setAccountType(AccountType.ADMIN);

    Account anotherStudentAccount = new Account();
    anotherStudentAccount.setFirstName("Charlie");
    anotherStudentAccount.setLastName("Brown");
    anotherStudentAccount.setUserName("charliebrown");
    anotherStudentAccount.setEmail("charlie.brown@example.com");
    anotherStudentAccount.setPassword("studentpassword");
    anotherStudentAccount.setAccountType(AccountType.STUDENT);

    accountRepository.save(studentAccount);
    accountRepository.save(adminAccount);
    accountRepository.save(anotherStudentAccount);

    // Find all student accounts
    List<Account> studentAccounts = accountRepository.findByAccountType(AccountType.STUDENT);
    assertEquals(2, studentAccounts.size());
    assertTrue(studentAccounts.stream().anyMatch(a -> a.getFirstName().equals("Alice")));
    assertTrue(studentAccounts.stream().anyMatch(a -> a.getFirstName().equals("Charlie")));

    // Find all admin accounts
    List<Account> adminAccounts = accountRepository.findByAccountType(AccountType.ADMIN);
    assertEquals(1, adminAccounts.size());
    assertEquals("Bob", adminAccounts.get(0).getFirstName());
  }

  @Test
  public void testFindAllAccounts() {
    // Create and save multiple accounts
    Account account1 = new Account();
    account1.setFirstName("Alice");
    account1.setLastName("Johnson");
    account1.setUserName("alicejohnson");
    account1.setEmail("alice.johnson@example.com");
    account1.setPassword("password123");
    account1.setAccountType(AccountType.STUDENT);

    Account account2 = new Account();
    account2.setFirstName("Bob");
    account2.setLastName("Smith");
    account2.setUserName("bobsmith");
    account2.setEmail("bob.smith@example.com");
    account2.setPassword("securepassword");
    account2.setAccountType(AccountType.ADMIN);

    Account account3 = new Account();
    account3.setFirstName("Charlie");
    account3.setLastName("Brown");
    account3.setUserName("charliebrown");
    account3.setEmail("charlie.brown@example.com");
    account3.setPassword("anotherpassword");
    account3.setAccountType(AccountType.PROFESSOR);

    accountRepository.save(account1);
    accountRepository.save(account2);
    accountRepository.save(account3);

    // Retrieve all accounts
    Iterable<Account> accounts = accountRepository.findAll();

    // Assertions
    long count = accounts.spliterator().getExactSizeIfKnown();
    assertEquals(3, count);

    // Check for specific accounts in the result
    assertTrue(accounts.iterator().hasNext());
    assertTrue(accounts.spliterator().getExactSizeIfKnown() > 0);
  }

  @Test
  public void testFindByUserNameAndPassword() {
    Account account = new Account();
    account.setFirstName("Alice");
    account.setLastName("Johnson");
    account.setUserName("alicejohnson");
    account.setEmail("a@b.com");
    account.setPassword("password123");

    accountRepository.save(account);

    Account retrievedAccount = accountRepository
        .findByUserNameAndPassword("alicejohnson", "password123");

    assertEquals("Alice", retrievedAccount.getFirstName());
  }
}
