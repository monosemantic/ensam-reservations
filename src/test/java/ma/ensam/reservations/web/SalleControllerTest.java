package ma.ensam.reservations.web;

import ma.ensam.reservations.dao.entities.Departement;
import ma.ensam.reservations.dao.entities.Role;
import ma.ensam.reservations.dao.entities.Salle;
import ma.ensam.reservations.dao.entities.TypeSalle;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dao.repositories.DepartementRepository;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dao.repositories.SalleRepository;
import ma.ensam.reservations.dao.repositories.UtilisateurRepository;
import ma.ensam.reservations.service.SalleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SalleController.class)
class SalleControllerTest {

  @Autowired
  private MockMvc mockMvc;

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

  @BeforeEach
  void setUp() {
    Utilisateur enseignant = new Utilisateur(2L, "Alami", "Sara", "sara.alami@ensam.ma", Role.ENSEIGNANT, null);
    session = new MockHttpSession();
    session.setAttribute("user", enseignant);
  }

  @Test
  void liste_sansSession_redirigeVersLogin() throws Exception {
    mockMvc.perform(get("/salles"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  void liste_enseignant_afficheSallesPaginationEtLiensNavbar() throws Exception {
    Departement info = new Departement(1L, "Génie Informatique", null);
    Salle amphi = new Salle(1L, "Amphi A", 120, TypeSalle.AMPHI, info, null);
    Page<Salle> page = new PageImpl<>(List.of(amphi), PageRequest.of(1, 5), 6);

    when(salleService.searchSalles("amphi", 1, 5)).thenReturn(page);

    mockMvc.perform(get("/salles").session(session)
            .param("keyword", "amphi")
            .param("page", "1"))
        .andExpect(status().isOk())
        .andExpect(view().name("salles"))
        .andExpect(content().string(containsString("Amphi A")))
        .andExpect(content().string(containsString("Génie Informatique")))
        .andExpect(content().string(containsString("/reservations/nouvelle?salleId=1")))
        .andExpect(content().string(containsString("Réserver")))
        .andExpect(content().string(containsString("/salles?page=0&amp;keyword=amphi")))
        .andExpect(content().string(containsString("Salles disponibles")))
        .andExpect(content().string(containsString("Mes réservations")))
        .andExpect(content().string(not(containsString("/admin/departements"))));
  }
}
