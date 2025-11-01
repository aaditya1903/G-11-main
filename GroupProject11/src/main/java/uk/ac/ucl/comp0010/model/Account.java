package uk.ac.ucl.comp0010.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.InvalidDataException;

/**
 * A class represents an account.
 */
@Entity
@Table(name = "account")
public class Account {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "account_type")
  private AccountType accountType;

  @Column(name = "first_name")
  private String firstName;

  @Column(name = "last_name")
  private String lastName;

  @Column(name = "username", unique = true)
  private String userName;

  @Column(name = "email", unique = true)
  private String email;

  @Column(name = "password")
  private String password;

  @OneToMany(mappedBy = "moduleLead", cascade = CascadeType.ALL)
  @JsonBackReference
  private List<Module> modules;

  @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
  private List<Registration> registrations;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public AccountType getAccountType() {
    return accountType;
  }

  /**
   * Set the account type.
   *
   * @param accountType the account type
   * @throws InvalidDataException if the account type is invalid
   */
  public void setAccountType(AccountType accountType) {
    if (accountType == null) {
      throw new InvalidDataException("Invalid account type");
    }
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

  /**
   * Set the email.
   *
   * @param email the email
   * @throws InvalidDataException if the email is invalid
   */
  public void setEmail(String email) {
    if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
      throw new InvalidDataException("Invalid email format: " + email);
    }
    this.email = email;
  }

  public String getFullName() {
    return firstName + " " + lastName;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public List<Module> getModules() {
    return modules;
  }

  public void setModules(List<Module> modules) {
    this.modules = modules;
  }

  public List<Registration> getRegistrations() {
    return registrations;
  }

  public void setRegistrations(List<Registration> registrations) {
    this.registrations = registrations;
  }
}
