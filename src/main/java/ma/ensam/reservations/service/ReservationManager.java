package ma.ensam.reservations.service;

import ma.ensam.reservations.dao.entities.Reservation;
import ma.ensam.reservations.dao.entities.Salle;
import ma.ensam.reservations.dao.entities.StatutReservation;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dto.ReservationForm;
import ma.ensam.reservations.exception.ChevauchementException;
import ma.ensam.reservations.exception.OperationInterditeException;
import ma.ensam.reservations.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationManager implements ReservationService {

  @Autowired
  private ReservationRepository reservationRepository;
  @Autowired
  private SalleService salleService;
  @Autowired
  private UtilisateurService utilisateurService;

  @Override
  public Reservation creerReservation(ReservationForm form, Long utilisateurId) {
    // Verifier que l'heure de fin est apres l'heure de debut
    if (form.getHeureDebut() == null || form.getHeureFin() == null
        || !form.getHeureFin().isAfter(form.getHeureDebut())) {
      throw new OperationInterditeException("L'heure de fin doit être après l'heure de début.");
    }

    Salle salle = salleService.getSalleById(form.getSalleId());
    Utilisateur utilisateur = utilisateurService.getUtilisateurById(utilisateurId);

    // Refuser le creneau s'il chevauche une reservation non refusee
    boolean chevauchement = reservationRepository.existsOverlappingReservation(
        salle.getId(),
        form.getDate(),
        form.getHeureDebut(),
        form.getHeureFin(),
        StatutReservation.REFUSEE);
    if (chevauchement) {
      throw new ChevauchementException("Cette salle est déjà réservée sur ce créneau.");
    }

    // Enregistrer la demande avec le statut initial EN_ATTENTE
    Reservation reservation = new Reservation();
    reservation.setDate(form.getDate());
    reservation.setHeureDebut(form.getHeureDebut());
    reservation.setHeureFin(form.getHeureFin());
    reservation.setMotif(form.getMotif());
    reservation.setStatut(StatutReservation.EN_ATTENTE);
    reservation.setSalle(salle);
    reservation.setUtilisateur(utilisateur);
    return reservationRepository.save(reservation);
  }

  @Override
  public List<Reservation> getReservationsByUtilisateur(Long utilisateurId) {
    return reservationRepository.findByUtilisateurId(utilisateurId);
  }

  @Override
  public List<Reservation> getAllReservations() {
    return reservationRepository.findAll();
  }

  @Override
  public Reservation getReservationById(Long id) {
    return reservationRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable (id=" + id + ")"));
  }

  @Override
  public Reservation validerReservation(Long id) {
    Reservation reservation = getReservationById(id);
    if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
      throw new OperationInterditeException("Seule une réservation en attente peut être validée.");
    }
    reservation.setStatut(StatutReservation.VALIDEE);
    return reservationRepository.save(reservation);
  }

  @Override
  public Reservation refuserReservation(Long id) {
    Reservation reservation = getReservationById(id);
    if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
      throw new OperationInterditeException("Seule une réservation en attente peut être refusée.");
    }
    reservation.setStatut(StatutReservation.REFUSEE);
    return reservationRepository.save(reservation);
  }
}
