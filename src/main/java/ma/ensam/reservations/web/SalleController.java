package ma.ensam.reservations.web;

import ma.ensam.reservations.dao.entities.Salle;
import ma.ensam.reservations.service.SalleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SalleController {

  @Autowired
  private SalleService salleService;

  @GetMapping("/salles")
  public String liste(Model model,
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "size", defaultValue = "5") int size,
      @RequestParam(name = "keyword", defaultValue = "") String keyword) {
    Page<Salle> pageSalles = salleService.searchSalles(keyword, page, size);
    model.addAttribute("listSalles", pageSalles.getContent());
    model.addAttribute("pages", new int[pageSalles.getTotalPages()]);
    model.addAttribute("currentPage", pageSalles.getNumber());
    model.addAttribute("keyword", keyword);
    return "salles";
  }
}
