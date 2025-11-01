package uk.ac.ucl.comp0010.exception;

/**
 * An exception thrown when an illegal argument is passed.
 */
public class IllegalArgumentException extends RuntimeException {
  public IllegalArgumentException(String message) {
    super(message);
  }
}