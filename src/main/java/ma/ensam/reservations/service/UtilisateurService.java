package ma.ensam.reservations.service;

import ma.ensam.reservations.dao.entities.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface UtilisateurService {

  List<Utilisateur> getAllUtilisateurs();

  Utilisateur getUtilisateurById(Long id);

  boolean emailDejaUtilise(String email, Long id);

  Utilisateur saveUtilisateur(Utilisateur utilisateur);

  void deleteUtilisateur(Long id);

  Optional<Utilisateur> getUtilisateurByEmail(String email);
}
