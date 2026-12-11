package tp_desarrollo.capital_humano.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tp_desarrollo.capital_humano.dto.OpcionRespuestaDTO;
import tp_desarrollo.capital_humano.dto.OpcionRespuestaGrupoDTO;
import tp_desarrollo.capital_humano.dto.OpcionRespuestaNombreDTO;
import tp_desarrollo.capital_humano.service.GestorOpciones;
import jakarta.servlet.http.HttpSession;

import java.util.List;

@RestController @RequestMapping("/api/opciones") @RequiredArgsConstructor
public class OpcionesController {
    private final GestorOpciones gestor;

    @GetMapping
    public List<OpcionRespuestaDTO> buscar(@RequestParam(required=false) String nombre, @RequestParam(defaultValue="false") boolean disponibles) {
        return gestor.buscar(new OpcionRespuestaNombreDTO(nombre),disponibles);
    }

    @GetMapping("/grupos")
    public List<OpcionRespuestaGrupoDTO> grupos(@RequestParam(required=false) String nombre) {
        return gestor.grupos(nombre);
    }

    @PostMapping
    public List<OpcionRespuestaDTO> alta(@RequestBody OpcionRespuestaGrupoDTO dto) {
        return gestor.altaGrupo(dto);
    }

    @DeleteMapping("/grupos")
    public void eliminarGrupo(@RequestParam String nombre, HttpSession sesion) {
        gestor.eliminarGrupo(nombre, (String) sesion.getAttribute("id"));
    }
}
