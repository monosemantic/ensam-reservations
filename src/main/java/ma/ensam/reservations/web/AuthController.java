package ma.ensam.reservations.web;

import ma.ensam.reservations.service.UtilisateurService;
import ma.ensam.reservations.dao.entities.Utilisateur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

  @Autowired
  private UtilisateurService utilisateurService;

  @GetMapping("/login")
  public String loginForm() {
    return "login";
  }

  @PostMapping("/login")
  public String login(@RequestParam String email, HttpSession session, Model model) {
    Optional<Utilisateur> user = utilisateurService.getUtilisateurByEmail(email);
    if (user.isEmpty()) {
      model.addAttribute("erreur", "Aucun utilisateur avec cet e-mail.");
      return "login";
    }
    session.setAttribute("user", user.get());
    return "redirect:/";
  }

  @GetMapping("/logout")
  public String logout(HttpSession session) {
    session.invalidate();
    return "redirect:/login";
  }
}
