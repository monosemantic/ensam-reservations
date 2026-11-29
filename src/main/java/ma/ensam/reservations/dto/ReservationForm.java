package ma.ensam.reservations.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationForm {

  @NotNull(message = "La salle est obligatoire")
  private Long salleId;

  @NotNull(message = "La date est obligatoire")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate date;

  @NotNull(message = "L'heure de début est obligatoire")
  @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
  private LocalTime heureDebut;

  @NotNull(message = "L'heure de fin est obligatoire")
  @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
  private LocalTime heureFin;

  @NotEmpty(message = "Le motif est obligatoire")
  @Size(max = 255, message = "255 caractères maximum")
  private String motif;
}
