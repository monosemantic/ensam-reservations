package ma.ensam.reservations.web;

import jakarta.servlet.RequestDispatcher;
import ma.ensam.reservations.dao.entities.Role;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dao.repositories.DepartementRepository;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dao.repositories.SalleRepository;
import ma.ensam.reservations.dao.repositories.UtilisateurRepository;
import ma.ensam.reservations.exception.OperationInterditeException;
import ma.ensam.reservations.exception.ResourceNotFoundException;
import ma.ensam.reservations.service.DepartementService;
import ma.ensam.reservations.service.SalleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminSalleController.class)
class GlobalExceptionHandlerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private SalleService salleService;
  @MockitoBean
  private DepartementService departementService;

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

  @BeforeEach
  void setUp() {
    Utilisateur admin = new Utilisateur(1L, "Bourghel", "Badr", "admin@ensam.ma", Role.ADMIN, null);
    adminSession = new MockHttpSession();
    adminSession.setAttribute("user", admin);
  }

  @Test
  void resourceNotFound_retourne404EtVueErreur() throws Exception {
    when(salleService.getSalleForm(99L))
        .thenThrow(new ResourceNotFoundException("Salle introuvable (id=99)"));

    mockMvc.perform(get("/admin/salles/99/modifier").session(adminSession))
        .andExpect(status().isNotFound())
        .andExpect(view().name("error"))
        .andExpect(content().string(containsString("404 - Page introuvable")))
        .andExpect(content().string(containsString("Salle introuvable (id=99)")));
  }

  @Test
  void urlInexistante_retourne404EtVueErreur() throws Exception {
    mockMvc.perform(get("/page-inexistante").session(adminSession))
        .andExpect(status().isNotFound())
        .andExpect(view().name("error"))
        .andExpect(content().string(containsString("404 - Page introuvable")));
  }

  @Test
  void operationInterdite_retourne403EtVueErreur() throws Exception {
    when(salleService.getAllSalles())
        .thenThrow(new OperationInterditeException("Action non autorisée"));

    mockMvc.perform(get("/admin/salles").session(adminSession))
        .andExpect(status().isForbidden())
        .andExpect(view().name("error"))
        .andExpect(content().string(containsString("403 - Accès refusé")))
        .andExpect(content().string(containsString("Action non autorisée")));
  }

  @Test
  void errorEndpoint403_affichePage403() throws Exception {
    mockMvc.perform(get("/error")
            .accept(MediaType.TEXT_HTML)
            .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 403))
        .andExpect(status().isForbidden())
        .andExpect(view().name("error"))
        .andExpect(content().string(containsString("403 - Accès refusé")))
        .andExpect(content().string(containsString("Vous n&#39;êtes pas autorisé à accéder à cette page.")));
  }

  @Test
  void exceptionInattendue_retourne500EtVueErreur() throws Exception {
    when(salleService.getAllSalles())
        .thenThrow(new RuntimeException("Erreur base"));

    mockMvc.perform(get("/admin/salles").session(adminSession))
        .andExpect(status().isInternalServerError())
        .andExpect(view().name("error"))
        .andExpect(content().string(containsString("500 - Erreur interne")));
  }
}
