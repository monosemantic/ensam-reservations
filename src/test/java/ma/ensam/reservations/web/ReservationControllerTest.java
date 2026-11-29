package ma.ensam.reservations.web;

import ma.ensam.reservations.dao.entities.*;
import ma.ensam.reservations.dao.repositories.DepartementRepository;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dao.repositories.SalleRepository;
import ma.ensam.reservations.dao.repositories.UtilisateurRepository;
import ma.ensam.reservations.dto.ReservationForm;
import ma.ensam.reservations.exception.ChevauchementException;
import ma.ensam.reservations.service.ReservationService;
import ma.ensam.reservations.service.SalleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ReservationService reservationService;
  @MockitoBean
  private SalleService salleService;

  // Dependances du CommandLineRunner de la classe principale
  @MockitoBean
  private DepartementRepository departementRepository;
  @MockitoBean
  private SalleRepository salleRepository;
  @MockitoBean
  private UtilisateurRepository utilisateurRepository;
  @MockitoBean
  private ReservationRepository reservationRepository;

  private MockHttpSession session;
  private Utilisateur enseignant;
  private Salle salle;

  @BeforeEach
  void setUp() {
    enseignant = new Utilisateur(2L, "Alami", "Sara", "sara.alami@ensam.ma", Role.ENSEIGNANT, null);
    session = new MockHttpSession();
    session.setAttribute("user", enseignant);
    salle = new Salle(1L, "Amphi A", 120, TypeSalle.AMPHI, null, null);
  }

  @Test
  void mesReservations_sansSession_redirigeVersLogin() throws Exception {
    mockMvc.perform(get("/reservations"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  void mesReservations_afficheListeEtBadges() throws Exception {
    Reservation r1 = new Reservation(1L, LocalDate.of(2026, 12, 1),
        LocalTime.of(9, 0), LocalTime.of(11, 0), "Cours JEE",
        StatutReservation.EN_ATTENTE, salle, enseignant);
    Reservation r2 = new Reservation(2L, LocalDate.of(2026, 12, 2),
        LocalTime.of(14, 0), LocalTime.of(16, 0), "TP Spring",
        StatutReservation.VALIDEE, salle, enseignant);
    Reservation r3 = new Reservation(3L, LocalDate.of(2026, 12, 3),
        LocalTime.of(10, 0), LocalTime.of(12, 0), "Examen",
        StatutReservation.REFUSEE, salle, enseignant);

    when(reservationService.getReservationsByUtilisateur(2L)).thenReturn(List.of(r1, r2, r3));

    mockMvc.perform(get("/reservations").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("reservations/mes-reservations"))
        .andExpect(content().string(containsString("Mes réservations")))
        .andExpect(content().string(containsString("bg-warning")))
        .andExpect(content().string(containsString("bg-success")))
        .andExpect(content().string(containsString("bg-danger")));
  }

  @Test
  void nouvelle_afficheFormulaire() throws Exception {
    when(salleService.getAllSalles()).thenReturn(List.of(salle));

    mockMvc.perform(get("/reservations/nouvelle").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("reservations/reservation-form"))
        .andExpect(content().string(containsString("Amphi A")));
  }

  @Test
  void nouvelle_avecSalleId_preselectionneSalle() throws Exception {
    when(salleService.getAllSalles()).thenReturn(List.of(salle));

    mockMvc.perform(get("/reservations/nouvelle").session(session).param("salleId", "1"))
        .andExpect(status().isOk())
        .andExpect(view().name("reservations/reservation-form"))
        .andExpect(model().attribute("reservationForm",
            org.hamcrest.Matchers.hasProperty("salleId", org.hamcrest.Matchers.is(1L))))
        .andExpect(content().string(containsString("selected=\"selected\"")));
  }

  @Test
  void save_valide_redirigeAvecSucces() throws Exception {
    mockMvc.perform(post("/reservations/save").session(session)
            .param("salleId", "1")
            .param("date", "2026-12-01")
            .param("heureDebut", "09:00")
            .param("heureFin", "11:00")
            .param("motif", "Cours JEE"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/reservations"))
        .andExpect(flash().attributeExists("succes"));

    verify(reservationService).creerReservation(any(ReservationForm.class), eq(2L));
  }

  @Test
  void save_heureFinInvalide_reafficheFormulaireAvecErreur() throws Exception {
    when(salleService.getAllSalles()).thenReturn(List.of(salle));

    mockMvc.perform(post("/reservations/save").session(session)
            .param("salleId", "1")
            .param("date", "2026-12-01")
            .param("heureDebut", "14:00")
            .param("heureFin", "12:00")
            .param("motif", "Cours JEE"))
        .andExpect(status().isOk())
        .andExpect(view().name("reservations/reservation-form"))
        .andExpect(model().attributeHasFieldErrors("reservationForm", "heureFin"));

    verify(reservationService, never()).creerReservation(any(), any());
  }

  @Test
  void save_champsManquants_reafficheFormulaireAvecErreurs() throws Exception {
    when(salleService.getAllSalles()).thenReturn(List.of(salle));

    mockMvc.perform(post("/reservations/save").session(session)
            .param("motif", ""))
        .andExpect(status().isOk())
        .andExpect(view().name("reservations/reservation-form"))
        .andExpect(model().attributeHasFieldErrors("reservationForm",
            "salleId", "date", "heureDebut", "heureFin", "motif"));

    verify(reservationService, never()).creerReservation(any(), any());
  }

  @Test
  void save_chevauchement_reafficheFormulaireAvecMessageErreur() throws Exception {
    when(salleService.getAllSalles()).thenReturn(List.of(salle));
    when(reservationService.creerReservation(any(ReservationForm.class), eq(2L)))
        .thenThrow(new ChevauchementException("Cette salle est déjà réservée sur ce créneau."));

    mockMvc.perform(post("/reservations/save").session(session)
            .param("salleId", "1")
            .param("date", "2026-12-01")
            .param("heureDebut", "09:00")
            .param("heureFin", "11:00")
            .param("motif", "Cours JEE"))
        .andExpect(status().isOk())
        .andExpect(view().name("reservations/reservation-form"))
        .andExpect(model().attributeExists("erreur"))
        .andExpect(content().string(containsString("Cette salle est déjà réservée sur ce créneau.")));
  }
}
