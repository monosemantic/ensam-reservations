package ma.ensam.reservations.web;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dto.ReservationForm;
import ma.ensam.reservations.exception.ChevauchementException;
import ma.ensam.reservations.service.ReservationService;
import ma.ensam.reservations.service.SalleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

  @Autowired
  private ReservationService reservationService;
  @Autowired
  private SalleService salleService;

  @GetMapping
  public String mesReservations(HttpSession session, Model model) {
    Utilisateur user = (Utilisateur) session.getAttribute("user");
    if (user == null) {
      return "redirect:/login";
    }
    model.addAttribute("listReservations", reservationService.getReservationsByUtilisateur(user.getId()));
    return "reservations/mes-reservations";
  }

  @GetMapping("/nouvelle")
  public String nouvelle(@RequestParam(required = false) Long salleId, Model model) {
    ReservationForm form = new ReservationForm();
    if (salleId != null) {
      form.setSalleId(salleId);
    }
    model.addAttribute("reservationForm", form);
    model.addAttribute("salles", salleService.getAllSalles());
    return "reservations/reservation-form";
  }

  @PostMapping("/save")
  public String save(@Valid @ModelAttribute("reservationForm") ReservationForm form,
      BindingResult result, HttpSession session, Model model, RedirectAttributes ra) {
    Utilisateur user = (Utilisateur) session.getAttribute("user");
    if (user == null) {
      return "redirect:/login";
    }
    // Verifier que l'heure de fin est apres l'heure de debut
    if (!result.hasFieldErrors("heureDebut") && !result.hasFieldErrors("heureFin")
        && !form.getHeureFin().isAfter(form.getHeureDebut())) {
      result.rejectValue("heureFin", "horaire", "L'heure de fin doit être après l'heure de début");
    }
    if (result.hasErrors()) {
      model.addAttribute("salles", salleService.getAllSalles());
      return "reservations/reservation-form";
    }
    try {
      reservationService.creerReservation(form, user.getId());
      ra.addFlashAttribute("succes", "Réservation enregistrée.");
      return "redirect:/reservations";
    } catch (ChevauchementException e) {
      // Reafficher le formulaire avec le message de chevauchement
      model.addAttribute("erreur", e.getMessage());
      model.addAttribute("salles", salleService.getAllSalles());
      return "reservations/reservation-form";
    }
  }
}
