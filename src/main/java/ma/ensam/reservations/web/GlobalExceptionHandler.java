package ma.ensam.reservations.web;

import ma.ensam.reservations.exception.OperationInterditeException;
import ma.ensam.reservations.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
    model.addAttribute("status", 404);
    model.addAttribute("message", ex.getMessage());
    return "error";
  }

  @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String handlePageNotFound(Model model) {
    model.addAttribute("status", 404);
    model.addAttribute("message", "La page demandée est introuvable.");
    return "error";
  }

  @ExceptionHandler(OperationInterditeException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public String handleForbidden(OperationInterditeException ex, Model model) {
    model.addAttribute("status", 403);
    model.addAttribute("message", ex.getMessage());
    return "error";
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public String handleServerError(Exception ex, Model model) {
    model.addAttribute("status", 500);
    model.addAttribute("message", "Une erreur interne est survenue.");
    return "error";
  }
}
