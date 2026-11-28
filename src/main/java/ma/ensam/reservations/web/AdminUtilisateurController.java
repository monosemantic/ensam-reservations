package ma.ensam.reservations.web;

import ma.ensam.reservations.service.UtilisateurService;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dao.entities.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ma.ensam.reservations.exception.OperationInterditeException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequestMapping("/admin/utilisateurs")
public class AdminUtilisateurController {

  @Autowired
  private UtilisateurService utilisateurService;

  @GetMapping
  public String liste(Model model) {
    model.addAttribute("listUtilisateurs", utilisateurService.getAllUtilisateurs());
    return "admin/utilisateurs";
  }

  @GetMapping("/nouveau")
  public String nouveau(Model model) {
    model.addAttribute("utilisateur", new Utilisateur());
    model.addAttribute("roles", Role.values());
    return "admin/utilisateur-form";
  }

  @GetMapping("/{id}/modifier")
  public String modifier(@PathVariable Long id, Model model) {
    model.addAttribute("utilisateur", utilisateurService.getUtilisateurById(id));
    model.addAttribute("roles", Role.values());
    return "admin/utilisateur-form";
  }

  @PostMapping("/save")
  public String save(@Valid @ModelAttribute("utilisateur") Utilisateur utilisateur,
      BindingResult result, Model model, RedirectAttributes ra) {
    if (!result.hasFieldErrors("email")
        && utilisateurService.emailDejaUtilise(utilisateur.getEmail(), utilisateur.getId())) {
      result.rejectValue("email", "doublon", "Cet e-mail est déjà utilisé");
    }
    if (result.hasErrors()) {
      model.addAttribute("roles", Role.values());
      return "admin/utilisateur-form";
    }
    utilisateurService.saveUtilisateur(utilisateur);
    ra.addFlashAttribute("succes", "Utilisateur enregistré.");
    return "redirect:/admin/utilisateurs";
  }

  @PostMapping("/{id}/supprimer")
  public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
    try {
      utilisateurService.deleteUtilisateur(id);
      ra.addFlashAttribute("succes", "Utilisateur supprimé.");
    } catch (OperationInterditeException e) {
      ra.addFlashAttribute("erreur", e.getMessage());
    }
    return "redirect:/admin/utilisateurs";
  }
}
