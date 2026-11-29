package ma.ensam.reservations.service;

import ma.ensam.reservations.dao.entities.*;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dto.ReservationForm;
import ma.ensam.reservations.exception.ChevauchementException;
import ma.ensam.reservations.exception.OperationInterditeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationManagerTest {

  @Mock
  private ReservationRepository reservationRepository;
  @Mock
  private SalleService salleService;
  @Mock
  private UtilisateurService utilisateurService;

  @InjectMocks
  private ReservationManager reservationManager;

  private Salle salle;
  private Utilisateur enseignant;
  private ReservationForm form;

  @BeforeEach
  void setUp() {
    salle = new Salle(1L, "Amphi A", 120, TypeSalle.AMPHI, null, null);
    enseignant = new Utilisateur(2L, "Alami", "Sara", "sara.alami@ensam.ma", Role.ENSEIGNANT, null);

    form = new ReservationForm();
    form.setSalleId(1L);
    form.setDate(LocalDate.of(2026, 12, 1));
    form.setHeureDebut(LocalTime.of(9, 0));
    form.setHeureFin(LocalTime.of(11, 0));
    form.setMotif("Cours JEE");
  }

  @Test
  void creerReservation_sansChevauchement_enregistreEnAttente() {
    when(salleService.getSalleById(1L)).thenReturn(salle);
    when(utilisateurService.getUtilisateurById(2L)).thenReturn(enseignant);
    when(reservationRepository.existsOverlappingReservation(
        1L, form.getDate(), form.getHeureDebut(), form.getHeureFin(), StatutReservation.REFUSEE))
        .thenReturn(false);
    when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

    Reservation saved = reservationManager.creerReservation(form, 2L);

    assertEquals(StatutReservation.EN_ATTENTE, saved.getStatut());
    assertEquals(salle, saved.getSalle());
    assertEquals(enseignant, saved.getUtilisateur());
    assertEquals("Cours JEE", saved.getMotif());
    verify(reservationRepository).save(any(Reservation.class));
  }

  @Test
  void creerReservation_avecChevauchement_leveChevauchementException() {
    when(salleService.getSalleById(1L)).thenReturn(salle);
    when(utilisateurService.getUtilisateurById(2L)).thenReturn(enseignant);
    when(reservationRepository.existsOverlappingReservation(
        1L, form.getDate(), form.getHeureDebut(), form.getHeureFin(), StatutReservation.REFUSEE))
        .thenReturn(true);

    assertThrows(ChevauchementException.class,
        () -> reservationManager.creerReservation(form, 2L));

    verify(reservationRepository, never()).save(any());
  }

  @Test
  void creerReservation_heureFinAvantDebut_leveException() {
    form.setHeureFin(LocalTime.of(9, 0));

    assertThrows(OperationInterditeException.class,
        () -> reservationManager.creerReservation(form, 2L));

    verify(reservationRepository, never()).save(any());
  }

  @Test
  void getReservationsByUtilisateur_retourneListe() {
    Reservation r = new Reservation(10L, form.getDate(), form.getHeureDebut(), form.getHeureFin(),
        "Cours JEE", StatutReservation.EN_ATTENTE, salle, enseignant);
    when(reservationRepository.findByUtilisateurId(2L)).thenReturn(List.of(r));

    List<Reservation> result = reservationManager.getReservationsByUtilisateur(2L);

    assertEquals(1, result.size());
    assertEquals(10L, result.get(0).getId());
  }
}
