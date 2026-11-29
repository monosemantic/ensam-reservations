package ma.ensam.reservations.web;

import ma.ensam.reservations.dao.entities.Reservation;
import ma.ensam.reservations.dao.entities.Role;
import ma.ensam.reservations.dao.entities.Salle;
import ma.ensam.reservations.dao.entities.StatutReservation;
import ma.ensam.reservations.dao.entities.TypeSalle;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dao.repositories.DepartementRepository;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dao.repositories.SalleRepository;
import ma.ensam.reservations.dao.repositories.UtilisateurRepository;
import ma.ensam.reservations.exception.OperationInterditeException;
import ma.ensam.reservations.service.ReservationService;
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
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminReservationController.class)
class AdminReservationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ReservationService reservationService;

  // Dependances du CommandLineRunner de la classe principale
  @MockitoBean
  private DepartementRepository departementRepository;
  @MockitoBean
  private SalleRepository salleRepository;
  @MockitoBean
  private UtilisateurRepository utilisateurRepository;
  @MockitoBean
  private ReservationRepository reservationRepository;

  private MockHttpSession adminSession;
  private MockHttpSession enseignantSession;
  private Utilisateur enseignant;
  private Salle salle;

  @BeforeEach
  void setUp() {
    Utilisateur admin = new Utilisateur(1L, "Bourghel", "Badr", "admin@ensam.ma", Role.ADMIN, null);
    enseignant = new Utilisateur(2L, "Alami", "Sara", "sara@ensam.ma", Role.ENSEIGNANT, null);
    adminSession = new MockHttpSession();
    adminSession.setAttribute("user", admin);
    enseignantSession = new MockHttpSession();
    enseignantSession.setAttribute("user", enseignant);
    salle = new Salle(1L, "Amphi A", 120, TypeSalle.AMPHI, null, null);
  }

  @Test
  void liste_sansSession_redirigeVersLogin() throws Exception {
    mockMvc.perform(get("/admin/reservations"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  void liste_nonAdmin_retourne403() throws Exception {
    mockMvc.perform(get("/admin/reservations").session(enseignantSession))
        .andExpect(status().isForbidden());
  }

  @Test
  void liste_admin_afficheBoutonsUniquementSurEnAttente() throws Exception {
    Reservation r1 = new Reservation(1L, LocalDate.of(2026, 12, 1),
        LocalTime.of(9, 0), LocalTime.of(11, 0), "Cours JEE",
        StatutReservation.EN_ATTENTE, salle, enseignant);
    Reservation r2 = new Reservation(2L, LocalDate.of(2026, 12, 2),
        LocalTime.of(14, 0), LocalTime.of(16, 0), "TP Spring",
        StatutReservation.VALIDEE, salle, enseignant);
    Reservation r3 = new Reservation(3L, LocalDate.of(2026, 12, 3),
        LocalTime.of(10, 0), LocalTime.of(12, 0), "Examen",
        StatutReservation.REFUSEE, salle, enseignant);

    when(reservationService.getAllReservations()).thenReturn(List.of(r1, r2, r3));

    mockMvc.perform(get("/admin/reservations").session(adminSession))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/reservations"))
        .andExpect(content().string(containsString("Sara Alami")))
        .andExpect(content().string(containsString("/admin/reservations/1/valider")))
        .andExpect(content().string(containsString("/admin/reservations/1/refuser")))
        .andExpect(content().string(not(containsString("/admin/reservations/2/valider"))))
        .andExpect(content().string(not(containsString("/admin/reservations/2/refuser"))))
        .andExpect(content().string(not(containsString("/admin/reservations/3/valider"))))
        .andExpect(content().string(not(containsString("/admin/reservations/3/refuser"))));
  }

  @Test
  void valider_admin_redirigeAvecSucces() throws Exception {
    mockMvc.perform(post("/admin/reservations/1/valider").session(adminSession))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/admin/reservations"))
        .andExpect(flash().attributeExists("succes"));

    verify(reservationService).validerReservation(1L);
  }

  @Test
  void refuser_admin_redirigeAvecSucces() throws Exception {
    mockMvc.perform(post("/admin/reservations/1/refuser").session(adminSession))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/admin/reservations"))
        .andExpect(flash().attributeExists("succes"));

    verify(reservationService).refuserReservation(1L);
  }

  @Test
  void valider_dejaTraitee_redirigeAvecErreur() throws Exception {
    doThrow(new OperationInterditeException("Seule une réservation en attente peut être validée."))
        .when(reservationService).validerReservation(2L);

    mockMvc.perform(post("/admin/reservations/2/valider").session(adminSession))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/admin/reservations"))
        .andExpect(flash().attributeExists("erreur"));
  }
}
