package uk.ac.ucl.comp0010.exception;

/**
 * An exception thrown when the data is invalid.
 */
public class InvalidDataException extends RuntimeException {
  public InvalidDataException(String message) {
    super(message);
  }
}
