package ma.ensam.reservations.service;

import ma.ensam.reservations.dao.entities.Reservation;
import ma.ensam.reservations.dto.ReservationForm;

import java.util.List;

public interface ReservationService {

  Reservation creerReservation(ReservationForm form, Long utilisateurId);

  List<Reservation> getReservationsByUtilisateur(Long utilisateurId);

  List<Reservation> getAllReservations();

  Reservation getReservationById(Long id);

  Reservation validerReservation(Long id);

  Reservation refuserReservation(Long id);
}
