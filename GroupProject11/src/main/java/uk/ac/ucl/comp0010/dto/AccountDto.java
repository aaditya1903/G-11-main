package uk.ac.ucl.comp0010.dto;

import uk.ac.ucl.comp0010.model.Account;

/**
 * AccountDto to handle account data transfer objects.
 */
public class AccountDto {

  private Long id;
  private String accountType;
  private String firstName;
  private String lastName;
  private String userName;
  private String email;

  /**
   * Constructor for AccountDto.
   *
   * @param account Account
   */
  public AccountDto(Account account) {
    this.id = account.getId();
    this.accountType = account.getAccountType().toString();
    this.firstName = account.getFirstName();
    this.lastName = account.getLastName();
    this.userName = account.getUserName();
    this.email = account.getEmail();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getAccountType() {
    return accountType;
  }

  public void setAccountType(String accountType) {
    this.accountType = accountType;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
