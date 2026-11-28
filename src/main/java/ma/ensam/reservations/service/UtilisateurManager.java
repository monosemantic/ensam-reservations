package ma.ensam.reservations.service;

import java.util.List;
import java.util.Optional;
import ma.ensam.reservations.dao.repositories.UtilisateurRepository;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import ma.ensam.reservations.dao.repositories.ReservationRepository;
import ma.ensam.reservations.exception.OperationInterditeException;
import org.springframework.stereotype.Service;

@Service
public class UtilisateurManager implements UtilisateurService {

  @Autowired
  private UtilisateurRepository utilisateurRepository;
  @Autowired
  private ReservationRepository reservationRepository;

  @Override
  public List<Utilisateur> getAllUtilisateurs() {
    return utilisateurRepository.findAll();
  }

  @Override
  public Utilisateur getUtilisateurById(Long id) {
    return utilisateurRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable (id=" + id + ")"));
  }

  @Override
  public boolean emailDejaUtilise(String email, Long id) {
    return id == null ? utilisateurRepository.existsByEmailIgnoreCase(email)
        : utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
  }

  @Override
  public Utilisateur saveUtilisateur(Utilisateur utilisateur) {
    return utilisateurRepository.save(utilisateur);
  }

  @Override
  public void deleteUtilisateur(Long id) {
    if (reservationRepository.existsByUtilisateurId(id)) {
      throw new OperationInterditeException("Impossible de supprimer : cet utilisateur a des réservations.");
    }
    utilisateurRepository.deleteById(id);
  }

  @Override
  public Optional<Utilisateur> getUtilisateurByEmail(String email) {
    return utilisateurRepository.findByEmailIgnoreCase(email.trim());
  }
}
