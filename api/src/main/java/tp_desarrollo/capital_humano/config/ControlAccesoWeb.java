package tp_desarrollo.capital_humano.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public class ControlAccesoWeb implements HandlerInterceptor {
    @Override public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        String ruta = req.getRequestURI();
        if (ruta.startsWith("/api/acceso/")) return true;
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("id") == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debe iniciar sesión");
        String perfil = (String)s.getAttribute("perfil");
        String necesario = ruta.startsWith("/api/micuestionario") ? "CANDIDATO" : "CONSULTOR";
        if (!necesario.equals(perfil)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene autorización para esta operación");
        return true;
    }
}
