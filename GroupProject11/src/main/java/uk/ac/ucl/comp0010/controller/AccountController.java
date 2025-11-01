package uk.ac.ucl.comp0010.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.AccountDto;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.service.AccountService;


/**
 * AccountController to handle account-related requests.
 */
@RestController
@RequestMapping("/account")
public class AccountController {

  private final AccountService accountService;

  public AccountController(AccountService accountService) {
    this.accountService = accountService;
  }

  /**
   * Create a new account with the given details.
   *
   * @param account The account details to create.
   * @return The created account.
   */
  @PostMapping("/create")
  public ResponseEntity<AccountDto> createAccount(@RequestBody Account account) {
    Account createdAccount = accountService.createAccount(account);
    return ResponseEntity.ok(new AccountDto(createdAccount));
  }

  /**
   * Create a new account with the given details.
   *
   * @param targetAccountId The accountId of the account to update.
   * @param newType The new account type.
   * @param adminId The ID of the admin updating the account.
   * @return The created account.
   */
  @PutMapping("/update/type")
  public ResponseEntity<AccountDto> updateAccountType(
      @RequestParam Long targetAccountId,
      @RequestParam AccountType newType,
      @RequestParam Long adminId
  ) {
    Account targetAccount = new Account();
    targetAccount.setId(targetAccountId);
    Account updatedAccount = accountService.updateAccountType(targetAccount, newType, adminId);
    return ResponseEntity.ok(new AccountDto(updatedAccount));
  }

  /**
   * Update the account details with the given details.
   *
   * @param updatedDetails The updated account details.
   * @param username The username of the account to update.
   * @param password The password of the account to update.
   * @return The updated account.
   */
  @PutMapping("/update")
  public ResponseEntity<AccountDto> updateAccountDetails(
      @RequestBody Account updatedDetails,
      @RequestParam String username,
      @RequestParam String password
  ) {
    Account updatedAccount = accountService.updateAccountDetails(updatedDetails,
        username, password);
    return ResponseEntity.ok(new AccountDto(updatedAccount));
  }

  /**
   * Delete the account with the given ID.
   *
   * @param accountId The ID of the account to delete.
   * @return A success message.
   */
  @DeleteMapping("/delete")
  public ResponseEntity<String> deleteAccount(
      @RequestParam Long accountId,
      @RequestParam String username,
      @RequestParam String password
  ) {
    Account accountToDelete = new Account();
    accountToDelete.setId(accountId);
    accountService.deleteAccount(accountToDelete, username, password);
    return ResponseEntity.ok("Account deleted successfully.");
  }

  /**
   * Get all accounts.
   *
   * @param adminId The ID of admin retrieving the accounts.
   * @return A list of all accounts.
   */
  @GetMapping
  public ResponseEntity<List<AccountDto>> getAllAccounts(@RequestParam Long adminId) {
    List<Account> accounts = accountService.getAllAccounts(adminId);
    List<AccountDto> accountDtos = accounts.stream().map(AccountDto::new)
        .collect(Collectors.toList());
    return ResponseEntity.ok(accountDtos);
  }

  /**
   * Login to an account.
   *
   * @param username The username of an account.
   * @param password The password of the account.
   * @return The account which matches the login credentials.
   */
  @GetMapping("/login")
  public ResponseEntity<AccountDto> login(
      @RequestParam String username,
      @RequestParam String password
  ) {
    Account account = accountService.getAccountByUsernameAndPassword(username, password);
    if (account == null) {
      throw new InvalidDataException("Invalid username or password.");
    }
    return ResponseEntity.ok(new AccountDto(account));
  }

}
