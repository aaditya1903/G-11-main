package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.AccountDto;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.ExceptionHandlerAdvice;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.service.AccountService;

import java.util.Collections;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AccountControllerTest {

  private MockMvc mockMvc;

  @Mock
  private AccountService accountService;

  @InjectMocks
  private AccountController accountController;

  private Account account;

  @BeforeEach
  public void setUp() {

    MockitoAnnotations.openMocks(this);
    accountController = new AccountController(accountService);
    mockMvc = standaloneSetup(accountController)
        .setControllerAdvice(new ExceptionHandlerAdvice())
        .build();
    account = new Account();
    account.setId(1L);
    account.setUserName("testuser");
    account.setPassword("password");
    account.setAccountType(AccountType.STUDENT);
  }

  @Test
  public void testCreateAccount() throws Exception {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    AccountDto accountDto = new AccountDto(account);

    when(accountService.createAccount(any(Account.class))).thenReturn(account);

    mockMvc.perform(post("/account/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":1,\"name\":\"Test Account\"}"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateAccountInvalidData() throws Exception {
    when(accountService.createAccount(any(Account.class))).thenThrow(
        new IllegalArgumentException(null));

    mockMvc.perform(post("/account/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":1,\"name\":\"Test Account\"}"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAccountType() throws Exception {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    AccountDto accountDto = new AccountDto(account);

    when(accountService.updateAccountType(any(Account.class), eq(AccountType.ADMIN), anyLong())).thenReturn(account);

    mockMvc.perform(put("/account/update/type?targetAccountId=1&newType=ADMIN&adminId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAccountTypeUnauthorisedAccess() throws Exception{
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    AccountDto accountDto = new AccountDto(account);

    when(accountService.updateAccountType(any(Account.class), eq(AccountType.ADMIN), anyLong())).thenThrow(new UnauthorisedAccessException("Only admins can perform this operation."));

    mockMvc.perform(put("/account/update/type?targetAccountId=1&newType=ADMIN&adminId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }



  @Test
  public void testUpdateAccountDetails() throws Exception {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);

    when(accountService.updateAccountDetails(any(Account.class), anyString(),
        anyString())).thenReturn(account);

    mockMvc.perform(put("/account/update?username=testuser&password=password")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":1,\"name\":\"Updated Account\"}"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAccountDetailsInvalidData() throws Exception {
    when(accountService.updateAccountDetails(any(Account.class), anyString(),
        anyString())).thenThrow(
        new IllegalArgumentException(null));

    mockMvc.perform(put("/account/update?username=testuser&password=password")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":1,\"name\":\"Updated Account\"}"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAccountDetailsUnauthorisedAccess() throws Exception {
    when(accountService.updateAccountDetails(any(Account.class), anyString(),
        anyString()))
        .thenThrow(new UnauthorisedAccessException("Only admins can perform this operation."));

    mockMvc.perform(put("/account/update?username=testuser&password=password")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":1,\"name\":\"Updated Account\"}"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteAccount() throws Exception {
    doNothing().when(accountService).deleteAccount(any(Account.class), anyString(), anyString());

    mockMvc.perform(delete("/account/delete?accountId=1&username=testuser&password=password"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteAccountUnauthorisedAccess() throws Exception {
    doThrow(new UnauthorisedAccessException("Only admins can perform this operation.")).when(
        accountService).deleteAccount(any(Account.class), anyString(), anyString());

    mockMvc.perform(delete("/account/delete?accountId=1&username=testuser&password=password"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAllAccounts() throws Exception {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    AccountDto accountDto = new AccountDto(account);

    when(accountService.getAllAccounts(anyLong())).thenReturn(Collections.singletonList(account));

    mockMvc.perform(get("/account?adminId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAllAccountsUnauthorisedAccess() throws Exception {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);
    AccountDto accountDto = new AccountDto(account);

    when(accountService.getAllAccounts(anyLong())).thenThrow(new UnauthorisedAccessException("Only admins can perform this operation."));

    mockMvc.perform(get("/account?adminId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testLogin_Success() {
    when(accountService.getAccountByUsernameAndPassword("testuser", "password")).thenReturn(account);

    ResponseEntity<AccountDto> response = accountController.login("testuser", "password");

    assertEquals(200, response.getStatusCode().value());
    assertEquals("testuser", Objects.requireNonNull(response.getBody()).getUserName());
  }

  @Test
  public void testLogin_InvalidCredentials() {
    when(accountService.getAccountByUsernameAndPassword("testuser", "wrongpassword")).thenReturn(null);

    assertThrows(InvalidDataException.class, () -> {
      accountController.login("testuser", "wrongpassword");
    });
  }

}
