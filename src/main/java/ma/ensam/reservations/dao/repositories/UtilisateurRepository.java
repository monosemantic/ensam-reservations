package ma.ensam.reservations.dao.repositories;

import ma.ensam.reservations.dao.entities.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
  boolean existsByEmailIgnoreCase(String email);

  boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

  List<Utilisateur> findByEmail(String email);

  Optional<Utilisateur> findByEmailIgnoreCase(String email);
}
