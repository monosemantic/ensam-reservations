package ma.ensam.reservations.web;

import ma.ensam.reservations.exception.OperationInterditeException;
import ma.ensam.reservations.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reservations")
public class AdminReservationController {

  @Autowired
  private ReservationService reservationService;

  @GetMapping
  public String liste(Model model) {
    model.addAttribute("listReservations", reservationService.getAllReservations());
    return "admin/reservations";
  }

  @PostMapping("/{id}/valider")
  public String valider(@PathVariable Long id, RedirectAttributes ra) {
    try {
      reservationService.validerReservation(id);
      ra.addFlashAttribute("succes", "Réservation validée.");
    } catch (OperationInterditeException e) {
      ra.addFlashAttribute("erreur", e.getMessage());
    }
    return "redirect:/admin/reservations";
  }

  @PostMapping("/{id}/refuser")
  public String refuser(@PathVariable Long id, RedirectAttributes ra) {
    try {
      reservationService.refuserReservation(id);
      ra.addFlashAttribute("succes", "Réservation refusée.");
    } catch (OperationInterditeException e) {
      ra.addFlashAttribute("erreur", e.getMessage());
    }
    return "redirect:/admin/reservations";
  }
}
