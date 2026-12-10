package tp_desarrollo.capital_humano.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tp_desarrollo.capital_humano.dto.CredencialesCandidatoDTO;
import tp_desarrollo.capital_humano.dto.CredencialesConsultorDTO;
import tp_desarrollo.capital_humano.dto.SesionDTO;
import tp_desarrollo.capital_humano.service.GestorAcceso;

@RestController @RequestMapping("/api/acceso") @RequiredArgsConstructor
public class AccesoController {
    private final GestorAcceso gestorAcceso;

    @PostMapping("/consultor")
    public SesionDTO consultor(@RequestBody CredencialesConsultorDTO dto, HttpServletRequest req) {

        if (!gestorAcceso.autenticar(dto)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario o la contraseña no son válidos");

        return iniciar(req, "CONSULTOR", dto.nombreUsuario().trim().toUpperCase(java.util.Locale.ROOT));
    }

    @PostMapping("/candidato")
    public SesionDTO candidato(@RequestBody CredencialesCandidatoDTO dto, HttpServletRequest req) {

        String id = gestorAcceso.autenticar(dto).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"));

        return iniciar(req, "CANDIDATO", id);
    }

    private SesionDTO iniciar(HttpServletRequest req, String perfil, String id) {
        HttpSession anterior = req.getSession(false);
        if (anterior != null) anterior.invalidate();
        HttpSession sesion = req.getSession(true); sesion.setAttribute("perfil", perfil); sesion.setAttribute("id", id); sesion.setMaxInactiveInterval(3600);
        return new SesionDTO(perfil, id);
    }
    @GetMapping("/sesion")

    public SesionDTO sesion(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("perfil") == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debe iniciar sesión");
        return new SesionDTO((String)s.getAttribute("perfil"), (String)s.getAttribute("id"));
    }
    @PostMapping("/salir")
    public void salir(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
    }
}
