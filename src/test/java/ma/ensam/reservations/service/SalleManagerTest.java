package ma.ensam.reservations.service;

import ma.ensam.reservations.dao.entities.Departement;
import ma.ensam.reservations.dao.entities.Salle;
import ma.ensam.reservations.dao.entities.TypeSalle;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.dao.repositories.SalleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalleManagerTest {

  @Mock
  private SalleRepository salleRepository;
  @Mock
  private ReservationRepository reservationRepository;
  @Mock
  private DepartementService departementService;

  @InjectMocks
  private SalleManager salleManager;

  @Test
  void searchSalles_avecMotCle_appelleRepository() {
    Departement info = new Departement(1L, "Génie Informatique", null);
    Salle amphi = new Salle(1L, "Amphi A", 120, TypeSalle.AMPHI, info, null);
    Page<Salle> page = new PageImpl<>(List.of(amphi), PageRequest.of(1, 5), 6);

    when(salleRepository.findByNomContainsIgnoreCase("amphi", PageRequest.of(1, 5))).thenReturn(page);

    Page<Salle> result = salleManager.searchSalles(" amphi ", 1, 5);

    assertEquals(1, result.getContent().size());
    assertEquals("Amphi A", result.getContent().get(0).getNom());
    verify(salleRepository).findByNomContainsIgnoreCase("amphi", PageRequest.of(1, 5));
  }

  @Test
  void searchSalles_motCleNullEtPageNegative_normaliseParametres() {
    Page<Salle> vide = new PageImpl<>(List.of());
    when(salleRepository.findByNomContainsIgnoreCase("", PageRequest.of(0, 5))).thenReturn(vide);

    Page<Salle> result = salleManager.searchSalles(null, -1, 5);

    assertEquals(0, result.getTotalElements());
    verify(salleRepository).findByNomContainsIgnoreCase("", PageRequest.of(0, 5));
  }
}
