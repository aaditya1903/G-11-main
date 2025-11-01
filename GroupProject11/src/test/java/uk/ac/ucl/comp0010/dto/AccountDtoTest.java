package uk.ac.ucl.comp0010.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.model.Account;


public class AccountDtoTest {

  @Test
  void test() {
    Account account = new Account();
    account.setId(1L);
    account.setFirstName("John");
    account.setLastName("Doe");
    account.setEmail("a@b.c");
    account.setAccountType(AccountType.STUDENT);
    account.setPassword("password");
    account.setModules(new ArrayList<>());
    account.setRegistrations(new ArrayList<>());

    AccountDto accountDto = new AccountDto(account);
    assertEquals(account.getId(), accountDto.getId());
    assertEquals(account.getFirstName(), accountDto.getFirstName());
    assertEquals(account.getLastName(), accountDto.getLastName());
    assertEquals(account.getEmail(), accountDto.getEmail());
    assertEquals(account.getAccountType().toString(), accountDto.getAccountType());
  }

  @Test
  void testSetters() {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    AccountDto accountDto = new AccountDto(account);
    accountDto.setId(1L);
    accountDto.setUserName("johndoe");
    accountDto.setFirstName("John");
    accountDto.setLastName("Doe");
    accountDto.setEmail("a@b.c");
    accountDto.setAccountType(AccountType.STUDENT.toString());

    assertEquals(1L, accountDto.getId());
    assertEquals("John", accountDto.getFirstName());
    assertEquals("Doe", accountDto.getLastName());
    assertEquals("a@b.c", accountDto.getEmail());
    assertEquals(AccountType.STUDENT.toString(), accountDto.getAccountType());
  }
}
