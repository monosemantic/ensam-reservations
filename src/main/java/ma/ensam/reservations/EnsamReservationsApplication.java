package ma.ensam.reservations;

import ma.ensam.reservations.dao.entities.*;
import ma.ensam.reservations.dao.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.LocalTime;

@SpringBootApplication
public class EnsamReservationsApplication {

  public static void main(String[] args) {
    SpringApplication.run(EnsamReservationsApplication.class, args);
  }

  @Bean
  CommandLineRunner initDatabase(
      DepartementRepository departementRepository,
      SalleRepository salleRepository,
      UtilisateurRepository utilisateurRepository,
      ReservationRepository reservationRepository) {
    return args -> {
      if (departementRepository.count() == 0) {
        Departement info = new Departement(null, "Génie Informatique", null);
        Departement indus = new Departement(null, "Génie Industriel", null);
        info = departementRepository.save(info);
        indus = departementRepository.save(indus);

        // Amphi A reste l'unique amphi pour garder la recherche "amphi" ciblee
        Salle amphiA = new Salle(null, "Amphi A", 120, TypeSalle.AMPHI, info, null);
        amphiA = salleRepository.save(amphiA);
        salleRepository.save(new Salle(null, "Salle TP 1", 30, TypeSalle.SALLE_TP, info, null));
        salleRepository.save(new Salle(null, "Salle TP 2", 30, TypeSalle.SALLE_TP, info, null));
        salleRepository.save(new Salle(null, "Salle Cours 1", 50, TypeSalle.SALLE_COURS, info, null));
        salleRepository.save(new Salle(null, "Salle Cours 2", 45, TypeSalle.SALLE_COURS, indus, null));
        salleRepository.save(new Salle(null, "Salle TP Automatisme", 25, TypeSalle.SALLE_TP, indus, null));

        Utilisateur admin = new Utilisateur(null, "Bourghel", "Badr Eddine", "bourghel.badreddine@ensam-casa.ma",
            Role.ADMIN,
            null);
        Utilisateur adam = new Utilisateur(null, "Achoubir", "Adam", "adam.achoubir@ensam.ma", Role.ADMIN, null);
        utilisateurRepository.save(admin);
        adam = utilisateurRepository.save(adam);

        // Reservation deja validee demain 9h-11h pour tester le chevauchement et le
        // creneau colle
        Reservation res = new Reservation(
            null,
            LocalDate.now().plusDays(1),
            LocalTime.of(9, 0),
            LocalTime.of(11, 0),
            "TP Spring Data JPA",
            StatutReservation.VALIDEE,
            amphiA,
            adam);
        reservationRepository.save(res);
      }

      // Compte enseignant garanti pour la demo de controle d'acces
      if (!utilisateurRepository.existsByEmailIgnoreCase("enseignant@ensam.ma")) {
        utilisateurRepository.save(
            new Utilisateur(null, "Alami", "Karim", "enseignant@ensam.ma", Role.ENSEIGNANT, null));
      }

      System.out.println("=== DB Counts ===");
      System.out.println("Departements: " + departementRepository.count());
      System.out.println("Salles: " + salleRepository.count());
      System.out.println("Utilisateurs: " + utilisateurRepository.count());
      System.out.println("Reservations: " + reservationRepository.count());
    };
  }
}
