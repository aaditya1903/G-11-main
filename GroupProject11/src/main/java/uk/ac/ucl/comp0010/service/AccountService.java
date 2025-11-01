package uk.ac.ucl.comp0010.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.repository.AccountRepository;

/**
 * A service manages Account.
 */
@Service
public class AccountService {

  @Autowired
  private AccountRepository accountRepository;

  /**
   * Create an account.
   *
   * @param account the account to be created
   * @return the created account
   */
  public Account createAccount(Account account) {
    account.setAccountType(AccountType.STUDENT);
    if (account.getUserName() == null || account.getUserName().isEmpty()
        || account.getPassword() == null || account.getPassword().isEmpty()) {
      throw new InvalidDataException("Username and Password are required to create an account.");
    }
    return accountRepository.save(account);
  }

  /**
   * Update the account-type of an account.
   *
   * @param targetAccount the account to be updated
   * @return the updated account
   */
  public Account updateAccountType(Account targetAccount, AccountType newType, Long adminId) {
    if (targetAccount.getAccountType() == newType) {
      throw new InvalidDataException("Account type is already " + newType + ".");
    }
    // Authenticate the admin by ID
    Optional<Account> admin = accountRepository.findById(adminId);
    if (admin.isEmpty() || admin.get().getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins can update account types.");
    }

    // Verify the target account exists in the repository
    Account existingTargetAccount = accountRepository.findById(targetAccount.getId()).orElseThrow(
        () -> new InvalidDataException("Account not found.")
    );

    // Update the target account's type
    if (existingTargetAccount.getAccountType() == AccountType.STUDENT) {
      existingTargetAccount.setRegistrations(null);
    } else if (existingTargetAccount.getAccountType() == AccountType.PROFESSOR) {
      existingTargetAccount.setModules(null);
    }
    existingTargetAccount.setAccountType(newType);
    return accountRepository.save(existingTargetAccount);
  }


  /**
   * Update an account.
   *
   * @param username the username
   * @param password the password
   * @return the updated account
   */

  public Account updateAccountDetails(Account updatedDetails,
      String username, String password) {
    // Verify the target account exists in the repository
    Optional<Account> existingAccount = accountRepository.findById(updatedDetails.getId());
    if (existingAccount.isEmpty()) {
      throw new InvalidDataException("Account not found.");
    }
    if (!Objects.equals(existingAccount.get().getUserName(), username)
        || !Objects.equals(existingAccount.get().getPassword(), password)) {
      throw new UnauthorisedAccessException("Invalid username or password.");
    }

    // Update account details
    Account account = getAccount(updatedDetails, existingAccount);

    // Save and return the updated account
    return accountRepository.save(account);
  }

  private static Account getAccount(Account updatedDetails, Optional<Account> existingAccount) {
    Account account = existingAccount.get();
    if (updatedDetails.getEmail() != null) {
      account.setEmail(updatedDetails.getEmail());
    }
    if (updatedDetails.getFirstName() != null && !updatedDetails.getFirstName().isEmpty()) {
      account.setFirstName(updatedDetails.getFirstName());
    }
    if (updatedDetails.getLastName() != null && !updatedDetails.getLastName().isEmpty()) {
      account.setLastName(updatedDetails.getLastName());
    }
    if (updatedDetails.getUserName() != null && !updatedDetails.getUserName().isEmpty()) {
      account.setUserName(updatedDetails.getUserName());
    }
    if (updatedDetails.getPassword() != null && !updatedDetails.getPassword().isEmpty()) {
      account.setPassword(updatedDetails.getPassword());
    }
    return account;
  }


  /**
   * Delete an account.
   *
   * @param account  the account to be deleted
   * @param username the username
   * @param password the password
   */
  public void deleteAccount(Account account, String username, String password) {
    // Verify the account exists in the repository
    Optional<Account> existingAccount = accountRepository.findById(account.getId());
    if (existingAccount.isEmpty()) {
      throw new InvalidDataException("Account not found.");
    }
    
    if (!Objects.equals(existingAccount.get().getUserName(), username)
        || !Objects.equals(existingAccount.get().getPassword(), password)) {
      throw new UnauthorisedAccessException("Only the account owner can delete the account.");
    }

    // Perform the deletion
    accountRepository.delete(existingAccount.get());
  }

  /**
   * List all account.
   *
   * @param adminId the ID of the admin
   * @return the list of all accounts
   */
  public List<Account> getAllAccounts(Long adminId) {
    // Authenticate the admin by ID
    Optional<Account> admin = accountRepository.findById(adminId);
    if (admin.isEmpty() || admin.get().getAccountType() != AccountType.ADMIN) {
      throw new UnauthorisedAccessException("Only admins can view all accounts.");
    }

    // Return the list of all accounts
    return (List<Account>) accountRepository.findAll();
  }

  /**
   * Get an account using username and password.
   *
   * @param username the username of the account
   * @param password the password of the account
   */
  public Account getAccountByUsernameAndPassword(String username, String password) {
    return accountRepository.findByUserNameAndPassword(username, password);
  }
}

