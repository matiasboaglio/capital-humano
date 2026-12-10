package tp_desarrollo.capital_humano.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.GestorCuestionarios;

@RestController
@RequestMapping("/api/micuestionario")
@RequiredArgsConstructor
public class CuestionarioController {

    private final GestorCuestionarios gestor;

    @GetMapping
    public CuestionarioActualDTO actual(HttpSession sesion){
        return gestor.actual((String)sesion.getAttribute("id"),false);
    }

    @PostMapping("/comenzar")
    public CuestionarioActualDTO comenzar(HttpSession sesion){
        return gestor.actual((String)sesion.getAttribute("id"),true);
    }

    @PostMapping("/responder")
    public CuestionarioActualDTO responder(@RequestBody RespuestaBloqueDTO dto, HttpSession sesion){
        return gestor.responder((String)sesion.getAttribute("id"),dto);
    }
}