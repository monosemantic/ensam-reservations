package ma.ensam.reservations.exception;

public class ChevauchementException extends RuntimeException {
  public ChevauchementException(String message) {
    super(message);
  }
}
