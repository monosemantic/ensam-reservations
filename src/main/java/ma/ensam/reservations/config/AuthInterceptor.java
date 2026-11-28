package ma.ensam.reservations.config;

import jakarta.servlet.http.*;
import org.springframework.web.servlet.HandlerInterceptor;
import ma.ensam.reservations.dao.entities.Utilisateur;
import ma.ensam.reservations.dao.entities.Role;

public class AuthInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws Exception {
    HttpSession session = request.getSession(false);
    Utilisateur user = (session == null) ? null : (Utilisateur) session.getAttribute("user");

    if (user == null) {
      response.sendRedirect(request.getContextPath() + "/login");
      return false;
    }
    if (request.getRequestURI().startsWith(request.getContextPath() + "/admin")
        && user.getRole() != Role.ADMIN) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé à l'administrateur");
      return false;
    }
    return true;
  }
}
