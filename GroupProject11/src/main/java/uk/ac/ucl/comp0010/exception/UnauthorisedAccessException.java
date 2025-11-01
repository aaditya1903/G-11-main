package uk.ac.ucl.comp0010.exception;

/**
 * An exception thrown when unauthorised access is attempted.
 */
public class UnauthorisedAccessException extends RuntimeException {
  public UnauthorisedAccessException(String message) {
    super(message);
  }
}